package com.clinicamedicalduarte.sociospro.auth.record;

public record RefreshAccessTokenResponseDTO(
        String accessToken,
        AuthResponseDTO authResponseDTO
) {
}
