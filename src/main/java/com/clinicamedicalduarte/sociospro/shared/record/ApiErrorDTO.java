package com.clinicamedicalduarte.sociospro.shared.record;

import java.time.Instant;
import java.util.Map;

public record ApiErrorDTO(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        Map<String, ValidationErrorDTO> validationErrors
) {
    public ApiErrorDTO(int status, String error, String code, String message) {
        this(Instant.now(), status, error, code, message, null);
    }

    public ApiErrorDTO(int status, String error, String code, String message, Map<String, ValidationErrorDTO> validationErrors) {
        this(Instant.now(), status, error, code, message, validationErrors);
    }
}
