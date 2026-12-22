package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.ecoloop.backend.dto.CreateWasteReportRequest;
import com.ecoloop.backend.dto.ReportImageRequest;
import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.entity.WasteReport;
import com.ecoloop.backend.exception.InvalidReportImageException;
import com.ecoloop.backend.exception.InvalidReportStatusException;
import com.ecoloop.backend.exception.ReportCancellationConflictException;
import com.ecoloop.backend.exception.ReportDailyLimitExceededException;
import com.ecoloop.backend.repository.ReportImageRepository;
import com.ecoloop.backend.repository.ReportStatusHistoryRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import com.ecoloop.backend.repository.WasteReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class WasteReportServiceTest {

    private static final String EMAIL = "citizen@example.com";

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private WasteReportRepository wasteReportRepository;

    @Mock
    private ReportImageRepository reportImageRepository;

    @Mock
    private ReportStatusHistoryRepository statusHistoryRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private WasteReportService wasteReportService;

    private UserProfile citizen;

    @BeforeEach
    void setUp() {
        citizen = new UserProfile();
        citizen.setId(42L);
        citizen.setEmail(EMAIL);
        citizen.setUserRole("CITIZEN");
        citizen.setAccountStatus("ACTIVE");
    }

    @Test
    void rejectsAnEleventhReportBeforeCheckingUploadedImages() {
        when(userProfileRepository.findByEmailIgnoreCaseForUpdate(EMAIL)).thenReturn(Optional.of(citizen));
        when(wasteReportRepository.countByReporterIdAndCreatedAtGreaterThanEqual(
                eq(42L),
                any(Instant.class)
        )).thenReturn(10L);

        assertThatThrownBy(() -> wasteReportService.createReport(EMAIL, request()))
                .isInstanceOf(ReportDailyLimitExceededException.class);

        verifyNoInteractions(cloudinaryService, reportImageRepository, statusHistoryRepository);
        verify(wasteReportRepository, never()).saveAndFlush(any());
    }

    @Test
    void refusesAnImageNotOwnedByTheAuthenticatedCitizen() {
        when(userProfileRepository.findByEmailIgnoreCaseForUpdate(EMAIL)).thenReturn(Optional.of(citizen));
        when(wasteReportRepository.countByReporterIdAndCreatedAtGreaterThanEqual(
                eq(42L),
                any(Instant.class)
        )).thenReturn(0L);
        when(cloudinaryService.isOwnedUpload(EMAIL, "another-owner/image", "https://res.cloudinary.com/demo/image.jpg"))
                .thenReturn(false);

        assertThatThrownBy(() -> wasteReportService.createReport(EMAIL, request()))
                .isInstanceOf(InvalidReportImageException.class);

        verify(wasteReportRepository, never()).saveAndFlush(any());
        verifyNoInteractions(reportImageRepository, statusHistoryRepository);
    }

    @Test
    void listsOnlyTheRequestedStatusForTheAuthenticatedCitizen() {
        when(userProfileRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(citizen));
        WasteReport report = new WasteReport();
        report.setReporterId(42L);
        report.setStatus("OPEN");
        when(wasteReportRepository.findByReporterIdAndStatus(eq(42L), eq("OPEN"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(report), PageRequest.of(0, 20), 1));

        var result = wasteReportService.getMyReports(EMAIL, "open", 0, 20);

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).status()).isEqualTo("OPEN");
        verify(wasteReportRepository, never()).findByReporterId(eq(42L), any(Pageable.class));
    }

    @Test
    void rejectsUnsupportedReportStatus() {
        when(userProfileRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(citizen));

        assertThatThrownBy(() -> wasteReportService.getMyReports(EMAIL, "UNKNOWN", 0, 20))
                .isInstanceOf(InvalidReportStatusException.class);
    }

    @Test
    void refusesToReturnAnotherCitizensReportDetails() {
        when(userProfileRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(citizen));
        WasteReport report = new WasteReport();
        report.setReporterId(99L);
        when(wasteReportRepository.findById(7L)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> wasteReportService.getReportDetails(EMAIL, 7L))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(reportImageRepository, statusHistoryRepository);
    }

    @Test
    void rejectsCancellationWhenReportIsAlreadyAssigned() {
        when(userProfileRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(citizen));
        WasteReport report = new WasteReport();
        report.setReporterId(42L);
        report.setStatus("ASSIGNED");
        when(wasteReportRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> wasteReportService.cancelReport(
                EMAIL,
                7L,
                new com.ecoloop.backend.dto.CancelWasteReportRequest("Changed my mind")
        )).isInstanceOf(ReportCancellationConflictException.class);

        verify(wasteReportRepository, never()).saveAndFlush(any());
        verifyNoInteractions(reportImageRepository, statusHistoryRepository);
    }

    private CreateWasteReportRequest request() {
        return new CreateWasteReportRequest(
                List.of(new ReportImageRequest(
                        "https://res.cloudinary.com/demo/image.jpg",
                        "another-owner/image"
                )),
                new BigDecimal("23.0225"),
                new BigDecimal("72.5714"),
                null,
                null
        );
    }
}
