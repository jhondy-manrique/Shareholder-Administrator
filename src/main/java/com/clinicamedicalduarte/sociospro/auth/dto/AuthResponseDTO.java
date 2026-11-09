package com.clinicamedicalduarte.sociospro.auth.dto;

import java.util.List;

public record AuthResponseDTO(
        String email,
        List<String> roles,
        String message,
        String jwt
) {
}

