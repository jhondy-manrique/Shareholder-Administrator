package com.clinicamedicalduarte.sociospro.auth.record;

import java.util.List;

public record AuthResponseDTO(
        String username,
        String email,
        List<String> roles,
        String code,
        String message
) {
}
