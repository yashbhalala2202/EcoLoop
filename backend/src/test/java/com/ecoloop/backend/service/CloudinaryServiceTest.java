package com.ecoloop.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.ecoloop.backend.config.CloudinaryProperties;
import com.ecoloop.backend.dto.UploadImageResponse;
import com.ecoloop.backend.exception.CloudinaryAssetNotFoundException;
import com.ecoloop.backend.exception.CloudinaryNotConfiguredException;
import com.ecoloop.backend.exception.InvalidImageUploadException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class CloudinaryServiceTest {

    private static final String OWNER_EMAIL = "citizen@example.com";
    private static final byte[] PNG_HEADER = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private CloudinaryProperties properties;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private CloudinaryService cloudinaryService;

    @Test
    void uploadReturnsSecureUrlAndStoresImageInOwnerFolder() throws Exception {
        when(properties.isConfigured()).thenReturn(true);
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(eq(PNG_HEADER), anyMap())).thenReturn(Map.of(
                "secure_url", "https://res.cloudinary.com/demo/image/upload/asset.png",
                "public_id", "ecoloop/owner/asset"
        ));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "image.png",
                "image/png",
                PNG_HEADER
        );

        UploadImageResponse response = cloudinaryService.uploadImage(OWNER_EMAIL, file);

        assertThat(response.secureUrl()).startsWith("https://");
        assertThat(response.publicId()).isEqualTo("ecoloop/owner/asset");
        ArgumentCaptor<Map<String, Object>> options = ArgumentCaptor.forClass(Map.class);
        verify(uploader).upload(eq(PNG_HEADER), options.capture());
        assertThat(options.getValue().get("public_id").toString())
                .matches("ecoloop/[a-f0-9]{64}/" + UUID_SUFFIX_PATTERN);
    }

    @Test
    void rejectsUnsupportedContentTypesAndInvalidFileSignatures() {
        MockMultipartFile unsupported = new MockMultipartFile(
                "file", "script.txt", "text/plain", "not an image".getBytes()
        );
        MockMultipartFile invalidPng = new MockMultipartFile(
                "file", "fake.png", "image/png", "not a png".getBytes()
        );

        assertThatThrownBy(() -> cloudinaryService.uploadImage(OWNER_EMAIL, unsupported))
                .isInstanceOf(InvalidImageUploadException.class)
                .hasMessageContaining("Only JPG, PNG, and WebP");
        assertThatThrownBy(() -> cloudinaryService.uploadImage(OWNER_EMAIL, invalidPng))
                .isInstanceOf(InvalidImageUploadException.class)
                .hasMessageContaining("contents do not match");
    }

    @Test
    void rejectsFilesLargerThanFiveMegabytes() {
        MockMultipartFile oversized = new MockMultipartFile(
                "file",
                "large.png",
                "image/png",
                new byte[5 * 1024 * 1024 + 1]
        );

        assertThatThrownBy(() -> cloudinaryService.uploadImage(OWNER_EMAIL, oversized))
                .isInstanceOf(InvalidImageUploadException.class)
                .hasMessageContaining("5 MB or smaller");
    }

    @Test
    void rejectsUploadWhenCloudinaryCredentialsAreMissing() {
        when(properties.isConfigured()).thenReturn(false);
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", PNG_HEADER
        );

        assertThatThrownBy(() -> cloudinaryService.uploadImage(OWNER_EMAIL, file))
                .isInstanceOf(CloudinaryNotConfiguredException.class);
    }

    @Test
    void onlyDeletesImagesInTheAuthenticatedUsersFolder() throws Exception {
        when(properties.isConfigured()).thenReturn(true);
        when(cloudinary.uploader()).thenReturn(uploader);
        String ownedPublicId = "ecoloop/" + ownerFolderHash(OWNER_EMAIL)
                + "/550e8400-e29b-41d4-a716-446655440000";
        when(uploader.destroy(eq(ownedPublicId), anyMap()))
                .thenReturn(Map.of("result", "ok"));

        cloudinaryService.deleteImage(OWNER_EMAIL, ownedPublicId);

        verify(uploader).destroy(eq(ownedPublicId), anyMap());
        assertThatThrownBy(() -> cloudinaryService.deleteImage(
                OWNER_EMAIL,
                "ecoloop/another-user/550e8400-e29b-41d4-a716-446655440000"
        )).isInstanceOf(CloudinaryAssetNotFoundException.class);
    }

    private String ownerFolderHash(String email) throws Exception {
        byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
                .digest(email.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return java.util.HexFormat.of().formatHex(hash);
    }

    private static final String UUID_SUFFIX_PATTERN =
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
}
