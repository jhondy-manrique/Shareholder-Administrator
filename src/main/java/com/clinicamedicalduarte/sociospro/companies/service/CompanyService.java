package com.clinicamedicalduarte.sociospro.companies.service;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.repository.CompanyRepository;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import static com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode.*;
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.COMPANY_CREATED_SUCCESS;

@Service
@AllArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;

    @Transactional
    public CompanyResponseDTO registerCompany(CompanyRequestDTO dto){

        String name = normalizeOptional(dto.name());
        String taxId = normalizeOptional(dto.taxId());
        Long totalShares = dto.totalShares();
        String address = normalizeOptional(dto.address());
        String rawEmail = normalizeOptional(dto.email());
        String email = rawEmail != null ? rawEmail.toLowerCase() : null;
        String phone = normalizeOptional(dto.phone());

        if (companyRepository.existsByNameIgnoreCase(name)){
            throw new ResourceDuplicatedException(COMPANY_NAME_EXISTS, "This company name already exists");
        }

        if (companyRepository.existsByTaxId(taxId)){
            throw new ResourceDuplicatedException(COMPANY_TAX_ID_EXISTS, "This company tax id already exists");
        }

        Company company = new Company(name,taxId,totalShares, address,phone,email);
        Company savedCompany = companyRepository.save(company);
        return new CompanyResponseDTO(savedCompany.getId(),
                savedCompany.getName(),
                savedCompany.getTaxId(),
                savedCompany.getAddress(),
                savedCompany.getPhone(),
                savedCompany.getEmail(),
                savedCompany.getTotalShares(),
                savedCompany.isActive(),
                COMPANY_CREATED_SUCCESS,
                savedCompany.getCreatedAt(),
                "Company has been created successfully"
                );
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
