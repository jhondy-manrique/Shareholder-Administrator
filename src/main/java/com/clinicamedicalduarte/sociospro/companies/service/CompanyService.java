package com.clinicamedicalduarte.sociospro.companies.service;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.CompanySummaryDTO;
import com.clinicamedicalduarte.sociospro.companies.record.RegisterCompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.repository.CompanyRepository;
import com.clinicamedicalduarte.sociospro.companies.utils.CompanySpecificationUtil;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.shared.record.PageResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode.*;
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.COMPANY_CREATED_SUCCESS;

@Service
@AllArgsConstructor
public class CompanyService {
    private final CompanyRepository companyRepository;


    @Transactional(readOnly = true)
    public PageResponse<CompanySummaryDTO> getCompanies(int page, int size, String search, Boolean status){
        String safeSearch = normalizeOptional(search);
        int safePage = Math.max(page,0);
        int safeSize = Math.clamp(size, 1, 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("createdAt").descending());
        Page<Company> companyList = companyRepository.findAll(CompanySpecificationUtil.withFilter(safeSearch, status), pageable);

        List<CompanySummaryDTO> companyListDTO = companyList.stream()
                .map(company -> new CompanySummaryDTO(company.getId(),
                        company.getName(),
                        company.getTaxId(),
                        company.getAddress(),
                        company.getPhone(),
                        company.getEmail(),
                        company.getTotalShares(),
                        company.isActive()))
                .toList();

        return new PageResponse<>(companyListDTO,
                companyList.getTotalElements(),
                companyList.getSize(),
                companyList.getTotalPages(),
                companyList.getNumber());
    }

    @Transactional
    public RegisterCompanyResponseDTO registerCompany(CompanyRequestDTO dto){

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
        return new RegisterCompanyResponseDTO(savedCompany.getId(),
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
