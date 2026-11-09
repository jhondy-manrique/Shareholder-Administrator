package com.clinicamedicalduarte.sociospro.shared.exceptions;

import java.time.Instant;
import java.util.Map;

public record ApiErrorDTO(
        Instant timestamp,
        int status,
        String error,
        String message,
        Map<String, String> validationErrors
) {
    public ApiErrorDTO(int status, String error, String message) {
        this(Instant.now(), status, error, message, null);
    }

    public ApiErrorDTO(int status, String error, String message, Map<String, String> validationErrors) {
        this(Instant.now(), status, error, message, validationErrors);
    }
}

