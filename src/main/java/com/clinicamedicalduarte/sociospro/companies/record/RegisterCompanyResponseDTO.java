package com.clinicamedicalduarte.sociospro.companies.record;

import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;

import java.time.Instant;

public record RegisterCompanyResponseDTO(
        Long id,
        String name,
        String taxId,
        String address,
        String phone,
        String email,
        Long totalShares,
        boolean isActive,
        SuccessCode code,
        Instant createdAt,
        String message
) {
}
