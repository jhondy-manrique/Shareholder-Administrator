package com.clinicamedicalduarte.sociospro.auth.dto;

import java.util.List;

public record AuthResponseDTO(
        String username,
        List<String> roles,
        String message
) {
}

