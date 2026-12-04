package com.clinicamedicalduarte.sociospro.companies.service;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.CompanySummaryDTO;
import com.clinicamedicalduarte.sociospro.companies.record.RegisterCompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.repository.CompanyRepository;
import com.clinicamedicalduarte.sociospro.companies.utils.CompanySpecificationUtil;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceNotFoundException;
import com.clinicamedicalduarte.sociospro.shared.record.ApiMessageDTO;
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
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.COMPANY_UPDATED_SUCCESS;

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

        CompanyRequestDTO companyRequestDTO = normalizeDto(dto);

        if (companyRepository.existsByNameIgnoreCase(companyRequestDTO.name())){
            throw new ResourceDuplicatedException(COMPANY_NAME_EXISTS, "This company name already exists");
        }

        if (companyRepository.existsByTaxIdIgnoreCase(companyRequestDTO.taxId())){
            throw new ResourceDuplicatedException(COMPANY_TAX_ID_EXISTS, "This company tax id already exists");
        }

        Company company = new Company(companyRequestDTO.name(),
                companyRequestDTO.taxId(),
                companyRequestDTO.totalShares(),
                companyRequestDTO.address(),
                companyRequestDTO.phone(),
                companyRequestDTO.email());

        Company savedCompany = companyRepository.save(company);
        return entityToDto(savedCompany, COMPANY_CREATED_SUCCESS, "Company has created successfully");

    }

    @Transactional
    public RegisterCompanyResponseDTO updateCompany(CompanyRequestDTO dto, Long id){

        CompanyRequestDTO companyRequestDTO = normalizeDto(dto);


        Company company = companyRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(COMPANY_NOT_FOUND,
                        "This company doesn't exists"));

        if (!company.getName().equals(dto.name())){
            if (companyRepository.existsByNameIgnoreCaseAndIdNot(companyRequestDTO.name(), id)){
                throw new ResourceDuplicatedException(COMPANY_NAME_EXISTS, "This company name already exists");
            }
        }

        if (!company.getTaxId().equals(companyRequestDTO.taxId())){
            if (companyRepository.existsByTaxIdIgnoreCaseAndIdNot(companyRequestDTO.taxId(), id)){
                throw new ResourceDuplicatedException(COMPANY_TAX_ID_EXISTS, "This company taxId already exists");
            }
        }
            company.setName(companyRequestDTO.name());
            company.setTaxId(companyRequestDTO.taxId());
            company.setTotalShares(companyRequestDTO.totalShares());
            company.setPhone(companyRequestDTO.phone());
            company.setAddress(companyRequestDTO.address());
            company.setEmail(companyRequestDTO.email());
            Company updatedCompany = companyRepository.save(company);
            return entityToDto(updatedCompany, COMPANY_UPDATED_SUCCESS, "Company has updated successfully");

    }

    @Transactional
    public ApiMessageDTO setActive(boolean active, Long id){
        Company company = companyRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(COMPANY_NOT_FOUND,
                        "This company doesn't exists"));

        company.setActive(active);
        companyRepository.save(company);
        return new ApiMessageDTO(SuccessCode.COMPANY_STATUS_UPDATED_SUCCESS.name(),
                "Status updated successfully");
    }

    private RegisterCompanyResponseDTO entityToDto(Company company, SuccessCode code, String message){
        return new RegisterCompanyResponseDTO(company.getId(),
                company.getName(),
                company.getTaxId(),
                company.getAddress(),
                company.getPhone(),
                company.getEmail(),
                company.getTotalShares(),
                company.isActive(),code,message);
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private CompanyRequestDTO normalizeDto(CompanyRequestDTO dto) {
        String rawEmail = normalizeOptional(dto.email());
        return new CompanyRequestDTO(
                normalizeOptional(dto.name()),
                normalizeOptional(dto.taxId()),
                dto.totalShares(),
                normalizeOptional(dto.address()),
                normalizeOptional(dto.phone()),
                rawEmail != null ? rawEmail.toLowerCase() : null
        );
    }

}
