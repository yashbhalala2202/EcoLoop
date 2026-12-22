package com.ecoloop.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.repository.ReportImageRepository;
import com.ecoloop.backend.repository.ReportStatusHistoryRepository;
import com.ecoloop.backend.repository.UserProfileRepository;
import com.ecoloop.backend.repository.WasteReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WasteReportApiIntegrationTest {

    private static final String OWNER_HASH =
            "ea4e36a829983d27e865b649cd10fcb61f2f1bcd857b47ab709e7adbe941ab68";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private WasteReportRepository wasteReportRepository;

    @Autowired
    private ReportImageRepository reportImageRepository;

    @Autowired
    private ReportStatusHistoryRepository statusHistoryRepository;

    @BeforeEach
    void setUp() {
        statusHistoryRepository.deleteAll();
        reportImageRepository.deleteAll();
        wasteReportRepository.deleteAll();
        userProfileRepository.deleteAll();
        UserProfile citizen = new UserProfile();
        citizen.setFullName("Asha Patel");
        citizen.setEmail("asha@example.com");
        citizen.setPasswordHash("hashed-password");
        citizen.setUserRole("CITIZEN");
        citizen.setAccountStatus("ACTIVE");
        citizen.setCreatedAt(Instant.now());
        citizen.setUpdatedAt(Instant.now());
        userProfileRepository.saveAndFlush(citizen);
    }

    @Test
    @WithMockUser(username = "asha@example.com", roles = "CITIZEN")
    void createsSubmittedReportWithImagesAndInitialHistory() throws Exception {
        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.imageUrls.length()").value(2))
                .andExpect(jsonPath("$.address").value("Ahmedabad"));

        assertThat(wasteReportRepository.count()).isEqualTo(1);
        assertThat(reportImageRepository.count()).isEqualTo(2);
        assertThat(statusHistoryRepository.count()).isEqualTo(1);
    }

    @Test
    @WithMockUser(username = "asha@example.com", roles = "CITIZEN")
    void rejectsInvalidCoordinatesAndMoreThanFivePhotos() throws Exception {
        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2).replace("23.0225000", "91.0")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(6)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2).replace(OWNER_HASH, "0".repeat(64))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "asha@example.com", roles = "CITIZEN")
    void limitsCitizensToTenReportsPerUtcDay() throws Exception {
        for (int index = 0; index < 10; index++) {
            mockMvc.perform(post("/api/v1/reports")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(reportRequest(2)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value("You can submit up to 10 waste reports per day."));

        assertThat(wasteReportRepository.count()).isEqualTo(10);
        assertThat(reportImageRepository.count()).isEqualTo(20);
        assertThat(statusHistoryRepository.count()).isEqualTo(10);
    }

    @Test
    void requiresAuthenticationAndCitizenRole() throws Exception {
        mockMvc.perform(post("/api/v1/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/reports")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                                .user("collector@example.com").roles("COLLECTOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportRequest(2)))
                .andExpect(status().isForbidden());
    }

    private String reportRequest(int imageCount) {
        StringBuilder images = new StringBuilder();
        for (int index = 1; index <= imageCount; index++) {
            String uuid = String.format("%08x-1111-1111-1111-%012x", index, index);
            if (index > 1) images.append(",\n");
            images.append("""
                    {
                      "secureUrl": "https://res.cloudinary.com/demo/image/upload/v1/ecoloop/%s/%s.jpg",
                      "publicId": "ecoloop/%s/%s"
                    }
                    """.formatted(OWNER_HASH, uuid, OWNER_HASH, uuid).trim());
        }
        return """
                {
                  "images": [%s],
                  "latitude": 23.0225000,
                  "longitude": 72.5714000,
                  "address": "Ahmedabad",
                  "description": "Waste beside the park"
                }
                """.formatted(images);
    }
}
