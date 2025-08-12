package com.example.jwt.jwt.exception;

import com.example.jwt.jwt.dto.ErrorResponse;

public class FileUploadException extends RuntimeException {
    private final ErrorResponse errorResponse;

    public FileUploadException(ErrorResponse errorResponse) {
        super(errorResponse.getMessage());
        this.errorResponse = errorResponse;
    }

    public ErrorResponse getErrorResponse() {
        return errorResponse;
    }
} 