package com.ecoloop.backend.service;

import java.io.IOException;
import java.net.URI;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.ecoloop.backend.config.CloudinaryProperties;
import com.ecoloop.backend.dto.UploadImageResponse;
import com.ecoloop.backend.exception.CloudinaryAssetNotFoundException;
import com.ecoloop.backend.exception.CloudinaryNotConfiguredException;
import com.ecoloop.backend.exception.CloudinaryOperationException;
import com.ecoloop.backend.exception.InvalidImageUploadException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CloudinaryService {

    private static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final String JPEG = "image/jpeg";
    private static final String PNG = "image/png";
    private static final String WEBP = "image/webp";

    private final Cloudinary cloudinary;
    private final CloudinaryProperties properties;

    public CloudinaryService(Cloudinary cloudinary, CloudinaryProperties properties) {
        this.cloudinary = cloudinary;
        this.properties = properties;
    }

    public UploadImageResponse uploadImage(String ownerEmail, MultipartFile file) {
        byte[] imageBytes = readAndValidate(file);
        ensureConfigured();
        String publicId = ownerFolder(ownerEmail) + "/" + UUID.randomUUID();

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    imageBytes,
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "overwrite", false,
                            "resource_type", "image"
                    )
            );
            Object secureUrl = result.get("secure_url");
            Object returnedPublicId = result.get("public_id");
            if (!(secureUrl instanceof String) || !(returnedPublicId instanceof String)) {
                throw new CloudinaryOperationException("Cloudinary returned an incomplete upload response.");
            }
            return new UploadImageResponse((String) secureUrl, (String) returnedPublicId);
        } catch (IOException exception) {
            throw new CloudinaryOperationException("The image could not be uploaded.", exception);
        }
    }

    public void deleteImage(String ownerEmail, String publicId) {
        ensureConfigured();
        if (!isOwnedPublicId(ownerEmail, publicId)) {
            throw new CloudinaryAssetNotFoundException();
        }

        try {
            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("invalidate", true, "resource_type", "image")
            );
            if ("not found".equals(result.get("result"))) {
                throw new CloudinaryAssetNotFoundException();
            }
            if (!"ok".equals(result.get("result"))) {
                throw new CloudinaryOperationException("Cloudinary could not delete the image.");
            }
        } catch (IOException exception) {
            throw new CloudinaryOperationException("The image could not be deleted.", exception);
        }
    }

    public boolean isOwnedUpload(String ownerEmail, String publicId, String secureUrl) {
        if (!isOwnedPublicId(ownerEmail, publicId) || secureUrl == null) {
            return false;
        }
        try {
            URI uri = URI.create(secureUrl);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && "res.cloudinary.com".equalsIgnoreCase(uri.getHost())
                    && uri.getPath().contains("/" + publicId + ".");
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private byte[] readAndValidate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageUploadException("Choose an image file to upload.");
        }
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new InvalidImageUploadException("Image files must be 5 MB or smaller.");
        }

        String contentType = file.getContentType();
        if (!JPEG.equals(contentType) && !PNG.equals(contentType) && !WEBP.equals(contentType)) {
            throw new InvalidImageUploadException("Only JPG, PNG, and WebP images are supported.");
        }

        try {
            byte[] bytes = file.getBytes();
            if (!matchesFileSignature(contentType, bytes)) {
                throw new InvalidImageUploadException("The file contents do not match the selected image type.");
            }
            return bytes;
        } catch (IOException exception) {
            throw new InvalidImageUploadException("The uploaded image could not be read.");
        }
    }

    private boolean matchesFileSignature(String contentType, byte[] bytes) {
        if (JPEG.equals(contentType)) {
            return bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
        }
        if (PNG.equals(contentType)) {
            byte[] signature = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
            if (bytes.length < signature.length) {
                return false;
            }
            for (int index = 0; index < signature.length; index++) {
                if (bytes[index] != signature[index]) {
                    return false;
                }
            }
            return true;
        }
        return WEBP.equals(contentType)
                && bytes.length >= 12
                && bytes[0] == 'R'
                && bytes[1] == 'I'
                && bytes[2] == 'F'
                && bytes[3] == 'F'
                && bytes[8] == 'W'
                && bytes[9] == 'E'
                && bytes[10] == 'B'
                && bytes[11] == 'P';
    }

    private String ownerFolder(String ownerEmail) {
        if (ownerEmail == null || ownerEmail.isBlank()) {
            throw new IllegalArgumentException("The authenticated user's email is required.");
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(ownerEmail.trim().toLowerCase(Locale.ROOT)
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return "ecoloop/" + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }

    private boolean isOwnedPublicId(String ownerEmail, String publicId) {
        String folder = ownerFolder(ownerEmail) + "/";
        return publicId != null && publicId.startsWith(folder)
                && publicId.substring(folder.length()).matches(
                        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
                );
    }

    private void ensureConfigured() {
        if (!properties.isConfigured()) {
            throw new CloudinaryNotConfiguredException();
        }
    }
}
