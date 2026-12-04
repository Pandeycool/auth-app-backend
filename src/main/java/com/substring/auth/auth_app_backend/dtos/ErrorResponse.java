package com.substring.auth.auth_app_backend.dtos;

import java.time.Instant;
import java.time.LocalDateTime;

public record ErrorResponse(String message,
                            int status,
                            String error,String path, Instant timestamp) {


    public ErrorResponse(String message, int status, String error,String path) {
        this(message, status, error,path,Instant.now());
    }
}