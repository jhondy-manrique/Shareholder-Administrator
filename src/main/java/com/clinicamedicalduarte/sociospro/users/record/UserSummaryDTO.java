package com.clinicamedicalduarte.sociospro.users.record;

import java.util.List;

public record UserSummaryDTO(
        Long id,
        String username,
        String email,
        List<String> roles,
        boolean isActive
) {
}
