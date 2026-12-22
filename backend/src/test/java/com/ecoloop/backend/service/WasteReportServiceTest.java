package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import com.ecoloop.backend.exception.InvalidReportImageException;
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
