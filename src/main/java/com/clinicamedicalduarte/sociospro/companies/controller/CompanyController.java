package com.clinicamedicalduarte.sociospro.companies.controller;

import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.service.CompanyService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/companies")
@AllArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping("/register")
    public ResponseEntity<CompanyResponseDTO> registerCompany(@Valid @RequestBody CompanyRequestDTO dto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(companyService.registerCompany(dto));
    }
}
