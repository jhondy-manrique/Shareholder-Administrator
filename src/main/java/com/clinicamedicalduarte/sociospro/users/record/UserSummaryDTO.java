package com.clinicamedicalduarte.sociospro.users.record;

public record UserSummaryDTO(
        Long id,
        String username,
        String email,
        boolean isActive
) {
}
