package com.ecoloop.backend.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.ecoloop.backend.dto.CreateWasteReportRequest;
import com.ecoloop.backend.dto.CancelWasteReportRequest;
import com.ecoloop.backend.dto.CollectorSummaryResponse;
import com.ecoloop.backend.dto.MyWasteReportResponse;
import com.ecoloop.backend.dto.PagedResponse;
import com.ecoloop.backend.dto.ReportImageRequest;
import com.ecoloop.backend.dto.ReportStatusHistoryResponse;
import com.ecoloop.backend.dto.WasteReportDetailResponse;
import com.ecoloop.backend.dto.WasteReportResponse;
import com.ecoloop.backend.entity.ReportImage;
import com.ecoloop.backend.entity.ReportStatusHistory;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.entity.WasteReport;
import com.ecoloop.backend.exception.ReportDailyLimitExceededException;
import com.ecoloop.backend.exception.ReportCancellationConflictException;
import com.ecoloop.backend.exception.InvalidReportImageException;
import com.ecoloop.backend.exception.InvalidReportStatusException;
import com.ecoloop.backend.exception.UserProfileNotFoundException;
import com.ecoloop.backend.exception.WasteReportNotFoundException;
import com.ecoloop.backend.repository.ReportImageRepository;
import com.ecoloop.backend.repository.ReportStatusHistoryRepository;
import com.ecoloop.backend.repository.CollectorSummaryProjection;
import com.ecoloop.backend.repository.UserProfileRepository;
import com.ecoloop.backend.repository.WasteReportRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WasteReportService {

    private static final long DAILY_REPORT_LIMIT = 10;
    private static final String CANCELLED_STATUS = "CANCELLED";
    private static final Set<String> CANCELLABLE_REPORT_STATUSES = Set.of(
            "SUBMITTED",
            "AI_PROCESSED",
            "OPEN"
    );
    private static final Set<String> REPORT_STATUSES = Set.of(
            "SUBMITTED",
            "AI_PROCESSED",
            "OPEN",
            "ASSIGNED",
            "IN_PROGRESS",
            "COMPLETED",
            "VERIFIED",
            "CLOSED",
            "DUPLICATE",
            "REJECTED",
            "DISPUTED",
            CANCELLED_STATUS
    );

    private final UserProfileRepository userProfileRepository;
    private final WasteReportRepository wasteReportRepository;
    private final ReportImageRepository reportImageRepository;
    private final ReportStatusHistoryRepository statusHistoryRepository;
    private final CloudinaryService cloudinaryService;

    public WasteReportService(
            UserProfileRepository userProfileRepository,
            WasteReportRepository wasteReportRepository,
            ReportImageRepository reportImageRepository,
            ReportStatusHistoryRepository statusHistoryRepository,
            CloudinaryService cloudinaryService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.wasteReportRepository = wasteReportRepository;
        this.reportImageRepository = reportImageRepository;
        this.statusHistoryRepository = statusHistoryRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @Transactional
    public WasteReportResponse createReport(String authenticatedEmail, CreateWasteReportRequest request) {
        UserProfile reporter = userProfileRepository.findByEmailIgnoreCaseForUpdate(authenticatedEmail)
                .orElseThrow(UserProfileNotFoundException::new);
        if (!"CITIZEN".equals(reporter.getUserRole())) {
            throw new AccessDeniedException("Only citizens can submit waste reports.");
        }
        if (!"ACTIVE".equals(reporter.getAccountStatus())) {
            throw new AccessDeniedException("This account cannot submit waste reports.");
        }

        Instant startOfUtcDay = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
        if (wasteReportRepository.countByReporterIdAndCreatedAtGreaterThanEqual(
                reporter.getId(),
                startOfUtcDay
        ) >= DAILY_REPORT_LIMIT) {
            throw new ReportDailyLimitExceededException();
        }

        Set<String> secureUrls = new HashSet<>();
        Set<String> publicIds = new HashSet<>();
        for (ReportImageRequest image : request.images()) {
            if (!cloudinaryService.isOwnedUpload(authenticatedEmail, image.publicId(), image.secureUrl())) {
                throw new InvalidReportImageException();
            }
            if (!secureUrls.add(image.secureUrl()) || !publicIds.add(image.publicId())) {
                throw new InvalidReportImageException();
            }
        }

        WasteReport report = new WasteReport();
        report.setReporterId(reporter.getId());
        report.setLatitude(request.latitude());
        report.setLongitude(request.longitude());
        report.setAddress(normalizeOptional(request.address()));
        report.setDescription(normalizeOptional(request.description()));
        WasteReport savedReport = wasteReportRepository.saveAndFlush(report);

        List<ReportImage> images = new ArrayList<>();
        for (int index = 0; index < request.images().size(); index++) {
            images.add(toReportImage(savedReport.getId(), request.images().get(index), index));
        }
        reportImageRepository.saveAll(images);

        ReportStatusHistory history = new ReportStatusHistory();
        history.setReportId(savedReport.getId());
        history.setChangedByUserId(reporter.getId());
        history.setNewStatus(savedReport.getStatus());
        statusHistoryRepository.save(history);

        return new WasteReportResponse(
                savedReport.getId(),
                savedReport.getStatus(),
                savedReport.getLatitude(),
                savedReport.getLongitude(),
                savedReport.getAddress(),
                savedReport.getDescription(),
                request.images().stream().map(ReportImageRequest::secureUrl).toList(),
                savedReport.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<MyWasteReportResponse> getMyReports(
            String authenticatedEmail,
            String status,
            int page,
            int size
    ) {
        UserProfile reporter = userProfileRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(UserProfileNotFoundException::new);
        if (!"CITIZEN".equals(reporter.getUserRole()) || !"ACTIVE".equals(reporter.getAccountStatus())) {
            throw new AccessDeniedException("This account cannot view waste reports.");
        }

        String normalizedStatus = normalizeStatus(status);
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
        );
        Page<WasteReport> reportPage = normalizedStatus == null
                ? wasteReportRepository.findByReporterId(reporter.getId(), pageRequest)
                : wasteReportRepository.findByReporterIdAndStatus(
                        reporter.getId(),
                        normalizedStatus,
                        pageRequest
                );

        List<Long> reportIds = reportPage.getContent().stream()
                .map(WasteReport::getId)
                .toList();
        Map<Long, List<String>> imageUrlsByReport = reportIds.isEmpty()
                ? Collections.emptyMap()
                : reportImageRepository.findByReportIdInOrderByReportIdAscSortOrderAsc(reportIds).stream()
                        .collect(Collectors.groupingBy(
                                ReportImage::getReportId,
                                Collectors.mapping(ReportImage::getImageUrl, Collectors.toList())
                        ));

        List<MyWasteReportResponse> content = reportPage.getContent().stream()
                .map(report -> new MyWasteReportResponse(
                        report.getId(),
                        report.getStatus(),
                        report.getAddress(),
                        report.getDescription(),
                        imageUrlsByReport.getOrDefault(report.getId(), List.of()),
                        report.getCreatedAt()
                ))
                .toList();

        return new PagedResponse<>(
                content,
                reportPage.getNumber(),
                reportPage.getSize(),
                reportPage.getTotalElements(),
                reportPage.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public WasteReportDetailResponse getReportDetails(String authenticatedEmail, Long reportId) {
        UserProfile citizen = requireActiveCitizen(authenticatedEmail);
        WasteReport report = findOwnedReport(citizen, reportId);
        return toReportDetailResponse(report);
    }

    @Transactional
    public WasteReportDetailResponse cancelReport(
            String authenticatedEmail,
            Long reportId,
            CancelWasteReportRequest request
    ) {
        UserProfile citizen = requireActiveCitizen(authenticatedEmail);
        WasteReport report = wasteReportRepository.findByIdForUpdate(reportId)
                .orElseThrow(WasteReportNotFoundException::new);
        ensureReportOwner(citizen, report);

        String previousStatus = report.getStatus();
        if (!CANCELLABLE_REPORT_STATUSES.contains(previousStatus)) {
            throw new ReportCancellationConflictException(previousStatus);
        }

        report.setStatus(CANCELLED_STATUS);
        WasteReport cancelledReport = wasteReportRepository.saveAndFlush(report);

        ReportStatusHistory history = new ReportStatusHistory();
        history.setReportId(reportId);
        history.setChangedByUserId(citizen.getId());
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(CANCELLED_STATUS);
        history.setReason(request.reason().trim());
        statusHistoryRepository.saveAndFlush(history);

        return toReportDetailResponse(cancelledReport);
    }

    private WasteReportDetailResponse toReportDetailResponse(WasteReport report) {
        Long reportId = report.getId();

        List<String> imageUrls = reportImageRepository.findByReportIdOrderBySortOrderAsc(reportId).stream()
                .map(ReportImage::getImageUrl)
                .toList();
        List<ReportStatusHistoryResponse> statusHistory =
                statusHistoryRepository.findByReportIdOrderByChangedAtAscIdAsc(reportId).stream()
                        .map(history -> new ReportStatusHistoryResponse(
                                history.getPreviousStatus(),
                                history.getNewStatus(),
                                history.getReason(),
                                history.getChangedAt()
                        ))
                        .toList();
        CollectorSummaryResponse assignedCollector = wasteReportRepository
                .findAssignedCollectorByReportId(reportId)
                .map(collector -> new CollectorSummaryResponse(
                        collector.getId(),
                        collector.getFullName(),
                        collector.getAvatarUrl()
                ))
                .orElse(null);

        return new WasteReportDetailResponse(
                report.getId(),
                report.getStatus(),
                report.getWasteType(),
                report.getSeverity(),
                report.getLatitude(),
                report.getLongitude(),
                report.getAddress(),
                report.getDescription(),
                imageUrls,
                report.getCreatedAt(),
                statusHistory,
                assignedCollector
        );
    }

    private UserProfile requireActiveCitizen(String authenticatedEmail) {
        UserProfile citizen = userProfileRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(UserProfileNotFoundException::new);
        if (!"CITIZEN".equals(citizen.getUserRole()) || !"ACTIVE".equals(citizen.getAccountStatus())) {
            throw new AccessDeniedException("This account cannot access waste reports.");
        }
        return citizen;
    }

    private WasteReport findOwnedReport(UserProfile citizen, Long reportId) {
        WasteReport report = wasteReportRepository.findById(reportId)
                .orElseThrow(WasteReportNotFoundException::new);
        ensureReportOwner(citizen, report);
        return report;
    }

    private void ensureReportOwner(UserProfile citizen, WasteReport report) {
        if (!citizen.getId().equals(report.getReporterId())) {
            throw new AccessDeniedException("You do not have permission to view this waste report.");
        }
    }

    private ReportImage toReportImage(Long reportId, ReportImageRequest request, int sortOrder) {
        ReportImage image = new ReportImage();
        image.setReportId(reportId);
        image.setImageUrl(request.secureUrl());
        image.setStoragePublicId(request.publicId());
        image.setSortOrder((short) sortOrder);
        return image;
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!REPORT_STATUSES.contains(normalized)) {
            throw new InvalidReportStatusException(status);
        }
        return normalized;
    }
}
