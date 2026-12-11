package com.clinicamedicalduarte.sociospro.shareholders.record;

import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;

public record ShareholderResponseDTO(
        Long id,
        Long userId,
        Long companyId,
        Long shares,
        boolean isActive,
        SuccessCode code,
        String message
) {
}
