package com.clinicamedicalduarte.sociospro.auth.record;

public record LoginResponseDTO(
        AuthResponseDTO authResponseDTO,
        String accessToken,
        String refreshToken
) {}
