package com.clinicamedicalduarte.sociospro.users.record;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegisterDTO (

    @NotBlank(message = "username could not be empty")
    @Size(min = 3, max = 50, message = "username must be between 3 and 50 characters")
    String username,

    @NotBlank(message = "email could not be empty")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            message = "please enter a valid email format")
    String email,

    @NotBlank(message = "password could not be empty")
    @Size(min = 8, message = "password should be at least 8 characters")
    String password,

    String confirmPassword

) {
    public boolean isPasswordMatching() {
        if (this.password == null || this.confirmPassword == null) {
            return false;
        }
        return this.password.equals(this.confirmPassword);
    }
}

