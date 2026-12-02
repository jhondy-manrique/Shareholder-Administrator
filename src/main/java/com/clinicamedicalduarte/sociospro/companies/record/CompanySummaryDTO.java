package com.clinicamedicalduarte.sociospro.companies.record;

public record CompanySummaryDTO(
        Long id,
        String name,
        String taxId,
        String address,
        String phone,
        String email,
        Long totalShares,
        boolean isActive
) {
}
