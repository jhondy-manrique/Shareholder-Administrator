package com.clinicamedicalduarte.sociospro.shareholders.record;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ShareholderRequestDTO(

        @NotNull(message = "User id couldn't be null")
        Long userId,

        @NotNull(message = "Shares couldn't be null")
        @Min(value = 1, message = "Shares couldn't be less than one")
        Long shares
) {
}
