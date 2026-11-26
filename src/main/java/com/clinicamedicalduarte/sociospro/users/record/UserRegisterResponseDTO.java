package com.clinicamedicalduarte.sociospro.users.record;

import java.util.List;

public record UserRegisterResponseDTO(
        Long id,
        String username,
        String email,
        List<String> roles,
        String code,
        String message
) {
}
