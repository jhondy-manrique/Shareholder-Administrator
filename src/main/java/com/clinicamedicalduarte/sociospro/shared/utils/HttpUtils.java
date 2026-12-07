package com.clinicamedicalduarte.sociospro.shared.utils;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.record.ApiErrorDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@NoArgsConstructor
public final class HttpUtils {


    public static String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * Escribe una respuesta {@link ApiErrorDTO} estandarizada directamente en filtros de Servlet.
     */
    public static void writeErrorResponse(
            HttpServletResponse response,
            ObjectMapper objectMapper,
            HttpStatus status,
            ErrorCode errorCode,
            String message
    ) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiErrorDTO error = new ApiErrorDTO(
                status.value(),
                status.getReasonPhrase(),
                errorCode.name(),
                message
        );

        objectMapper.writeValue(response.getWriter(), error);
    }
}
