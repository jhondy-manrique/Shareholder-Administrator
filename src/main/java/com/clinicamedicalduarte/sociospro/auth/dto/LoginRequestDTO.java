package com.clinicamedicalduarte.sociospro.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "username could not be empty")
        String username,

        @NotBlank(message = "password could not be empty")
        String password
) {
}

