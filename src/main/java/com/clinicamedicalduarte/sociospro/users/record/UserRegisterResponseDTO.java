package com.clinicamedicalduarte.sociospro.users.record;

import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;

import java.util.List;

public record UserRegisterResponseDTO(
        Long id,
        String username,
        String email,
        List<String> roles,
        SuccessCode code,
        String message
) {
}
