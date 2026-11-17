package com.clinicamedicalduarte.sociospro.auth.record;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "email could not be empty")
        @Email(message = "Please enter a valid email format")
        String email,

        @NotBlank(message = "password could not be empty")
        String password,

        boolean rememberMe
) {
}

