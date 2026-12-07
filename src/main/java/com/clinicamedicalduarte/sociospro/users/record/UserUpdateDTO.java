package com.clinicamedicalduarte.sociospro.users.record;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UserUpdateDTO(

        @NotBlank(message = "username could not be empty")
        @Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
        String username,

        @NotBlank(message = "email could not be empty")
        @Size(max = 100, message = "Email cannot exceed 100 characters")
        @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
                message = "please enter a valid email format")
        String email,

        @NotEmpty(message = "User should has at least a role")
        List<@NotBlank(message = "Role cannot be empty") String> roles
) {
}
