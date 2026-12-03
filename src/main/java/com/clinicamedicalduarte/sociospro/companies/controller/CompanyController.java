package com.clinicamedicalduarte.sociospro.companies.controller;

import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.CompanySummaryDTO;
import com.clinicamedicalduarte.sociospro.companies.record.RegisterCompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.service.CompanyService;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.record.ApiMessageDTO;
import com.clinicamedicalduarte.sociospro.shared.record.PageResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companies")
@AllArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<PageResponse<CompanySummaryDTO>> getCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean status
    ) {
        PageResponse<CompanySummaryDTO> pageResponse = companyService.getCompanies(page, size, search, status);
        return ResponseEntity.status(200).body(pageResponse);
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterCompanyResponseDTO> registerCompany(@Valid @RequestBody CompanyRequestDTO dto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(companyService.registerCompany(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RegisterCompanyResponseDTO> updateCompany(
            @Valid @RequestBody CompanyRequestDTO dto,
            @PathVariable() Long id){

        RegisterCompanyResponseDTO responseDTO = companyService.updateCompany(dto, id);
        return ResponseEntity.ok().body(responseDTO);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiMessageDTO> statusCompany(
            @PathVariable() Long id,
            @RequestParam() boolean status){

        ApiMessageDTO apiMessageDTO = companyService.setActive(status,id);
        return ResponseEntity.ok().
                body(apiMessageDTO);
    }
}
