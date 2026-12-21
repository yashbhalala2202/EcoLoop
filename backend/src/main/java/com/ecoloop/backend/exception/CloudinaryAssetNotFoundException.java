package com.ecoloop.backend.exception;

public class CloudinaryAssetNotFoundException extends RuntimeException {

    public CloudinaryAssetNotFoundException() {
        super("The uploaded image was not found.");
    }
}
