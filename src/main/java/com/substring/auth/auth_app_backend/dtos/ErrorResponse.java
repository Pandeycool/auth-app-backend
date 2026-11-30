package com.substring.auth.auth_app_backend.dtos;

import java.time.Instant;
import java.time.LocalDateTime;

public record ErrorResponse(String message,
                            int status,
                            String error, Instant timestamp) {


    public ErrorResponse(String message, int status, String error) {
        this(message, status, error, Instant.now());
    }
}