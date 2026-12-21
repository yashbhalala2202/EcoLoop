package com.ecoloop.backend;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecoloop.backend.dto.UploadImageResponse;
import com.ecoloop.backend.service.CloudinaryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImageUploadApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CloudinaryService cloudinaryService;

    @Test
    @WithMockUser(username = "citizen@example.com")
    void uploadReturnsSecureUrlAndPublicId() throws Exception {
        when(cloudinaryService.uploadImage(eq("citizen@example.com"), any()))
                .thenReturn(new UploadImageResponse(
                        "https://res.cloudinary.com/demo/image/upload/test.png",
                        "ecoloop/owner/test"
                ));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.png",
                "image/png",
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}
        );

        mockMvc.perform(multipart("/api/v1/uploads/image").file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.secureUrl")
                        .value("https://res.cloudinary.com/demo/image/upload/test.png"))
                .andExpect(jsonPath("$.publicId").value("ecoloop/owner/test"));

        verify(cloudinaryService).uploadImage(eq("citizen@example.com"), any());
    }

    @Test
    @WithMockUser(username = "citizen@example.com")
    void deleteUsesAuthenticatedOwnerAndReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/uploads/image")
                        .param("publicId", "ecoloop/owner/test"))
                .andExpect(status().isNoContent());

        verify(cloudinaryService).deleteImage("citizen@example.com", "ecoloop/owner/test");
    }

    @Test
    void imageUploadRequiresAuthentication() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.png", "image/png", new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/api/v1/uploads/image").file(file))
                .andExpect(status().isUnauthorized());
    }
}
