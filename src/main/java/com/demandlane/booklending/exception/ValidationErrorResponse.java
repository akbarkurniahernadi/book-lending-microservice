package com.demandlane.booklending.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ValidationErrorResponse(
    int status,
    String message,
    Map<String, String> errors,
    LocalDateTime timestamp
) {
    public ValidationErrorResponse(Map<String, String> errors) {
        this(400, "Validation failed", errors, LocalDateTime.now());
    }
}
