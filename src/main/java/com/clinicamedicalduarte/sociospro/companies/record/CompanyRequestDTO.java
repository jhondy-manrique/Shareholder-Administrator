package com.clinicamedicalduarte.sociospro.companies.record;

import jakarta.validation.constraints.*;

public record CompanyRequestDTO(

        @NotBlank(message = "Name could not be blank")
        @Size(min = 3, max = 150, message = "Company name need to be between 3 and 150 characters ")
        String name,

        @NotBlank(message = "Tax id could not be blank")
        @Size(max = 50, message = "Tax id couldn't be more than 50 characters")
        String taxId,

        @NotNull(message = "Shares could no be blank")
        @Min(value = 0, message = "Shares should be positive")
        Long totalShares,

        @Size(max = 255, message = "Company address  couldn't be more than 255 characters")
        String address,

        @Size(max = 30, message = "Company phone couldn't be more than 30 characters")
        String phone,

        @Size(max = 100, message = "Company email couldn't be more than 100 characters")
        @Email(message = "Please provide a valid email format")
        String email
) {
}
