package com.ecoloop.backend.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.ecoloop.backend.dto.CreateWasteReportRequest;
import com.ecoloop.backend.dto.ReportImageRequest;
import com.ecoloop.backend.dto.WasteReportResponse;
import com.ecoloop.backend.entity.ReportImage;
import com.ecoloop.backend.entity.ReportStatusHistory;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.entity.WasteReport;
import com.ecoloop.backend.exception.ReportDailyLimitExceededException;
import com.ecoloop.backend.exception.InvalidReportImageException;
import com.ecoloop.backend.exception.UserProfileNotFoundException;
import com.ecoloop.backend.repository.ReportImageRepository;
import com.ecoloop.backend.repository.ReportStatusHistoryRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import com.ecoloop.backend.repository.WasteReportRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WasteReportService {

    private static final long DAILY_REPORT_LIMIT = 10;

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
}
