package com.ecoloop.backend.controller;

import com.ecoloop.backend.dto.UploadImageResponse;
import com.ecoloop.backend.service.CloudinaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/uploads/image")
public class ImageUploadController {

    private final CloudinaryService cloudinaryService;

    public ImageUploadController(CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
    }

    @PostMapping
    public ResponseEntity<UploadImageResponse> uploadImage(
            Authentication authentication,
            @RequestParam("file") MultipartFile file
    ) {
        UploadImageResponse response = cloudinaryService.uploadImage(authentication.getName(), file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteImage(
            Authentication authentication,
            @RequestParam String publicId
    ) {
        cloudinaryService.deleteImage(authentication.getName(), publicId);
    }
}
