package com.clinicamedicalduarte.sociospro.companies.record;

import jakarta.validation.constraints.*;

public record CompanyRequestDTO(

        @NotBlank(message = "Name could not be blank")
        @Size(min = 3, max = 100, message = "Company name need to be between 3 and 100 characters ")
        String name,

        @NotBlank(message = "Tax id could not be blank")
        String taxId,

        @NotBlank(message = "Shares could no be blank")
        @Min(value = 0, message = "Shares should be positive")
        Long totalShares,

        @NotBlank(message = "Address could not be blank")
        String address,

        @NotBlank(message = "Phone number could not be blank")
        String phone,

        @NotBlank(message = "Email could not be blank")
        @Email(message = "Please provide a valid email format")
        String email
) {
}
