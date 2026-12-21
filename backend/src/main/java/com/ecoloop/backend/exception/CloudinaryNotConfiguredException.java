package com.ecoloop.backend.exception;

public class CloudinaryNotConfiguredException extends RuntimeException {

    public CloudinaryNotConfiguredException() {
        super("Image uploads are not configured. Set the Cloudinary environment variables.");
    }
}
