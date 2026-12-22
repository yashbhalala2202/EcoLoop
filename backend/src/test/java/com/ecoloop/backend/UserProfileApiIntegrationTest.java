package com.ecoloop.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class UserProfileApiIntegrationTest {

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
        UserProfile profile = new UserProfile();
        profile.setFullName("Asha Patel");
        profile.setEmail("asha@example.com");
        profile.setPhone("+919876543210");
        profile.setPasswordHash("hashed-password");
        profile.setUserRole("CITIZEN");
        profile.setAccountStatus("ACTIVE");
        profile.setCreatedAt(Instant.now());
        profile.setUpdatedAt(Instant.now());
        userProfileRepository.saveAndFlush(profile);
    }

    @Test
    @WithMockUser(username = "asha@example.com")
    void getMeReturnsAuthenticatedUsersProfileWithoutSecrets() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.fullName").value("Asha Patel"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @WithMockUser(username = "asha@example.com")
    void putMePersistsProfileFieldsAndDoesNotAllowEmailChanges() throws Exception {
        mockMvc.perform(put("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Asha P.",
                                  "email": "attacker@example.com",
                                  "phone": "+919876543210",
                                  "address": "10 Green Street",
                                  "city": "Ahmedabad",
                                  "avatarUrl": "https://images.example.com/asha.png"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Asha P."))
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.city").value("Ahmedabad"))
                .andExpect(jsonPath("$.avatarUrl").value("https://images.example.com/asha.png"));

        UserProfile saved = userProfileRepository.findByEmailIgnoreCase("asha@example.com")
                .orElseThrow();
        org.assertj.core.api.Assertions.assertThat(saved.getAddress()).isEqualTo("10 Green Street");
        org.assertj.core.api.Assertions.assertThat(saved.getCity()).isEqualTo("Ahmedabad");
        org.assertj.core.api.Assertions.assertThat(saved.getEmail()).isEqualTo("asha@example.com");
    }

    @Test
    void profileEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "asha@example.com")
    void updateRejectsInvalidPhoneAndAvatarUrls() throws Exception {
        mockMvc.perform(put("/api/v1/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Asha",
                                  "phone": "not-a-phone",
                                  "avatarUrl": "javascript:alert(1)"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/v1/users/me"));
    }
}
