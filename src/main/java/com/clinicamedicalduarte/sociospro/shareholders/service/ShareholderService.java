package com.clinicamedicalduarte.sociospro.shareholders.service;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.companies.repository.CompanyRepository;
import com.clinicamedicalduarte.sociospro.shared.exceptions.BusinessValidationException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDeactivatedException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceNotFoundException;
import com.clinicamedicalduarte.sociospro.shareholders.entity.Shareholder;
import com.clinicamedicalduarte.sociospro.shareholders.record.ShareholderRequestDTO;
import com.clinicamedicalduarte.sociospro.shareholders.record.ShareholderResponseDTO;
import com.clinicamedicalduarte.sociospro.shareholders.repository.ShareholderRepository;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import com.clinicamedicalduarte.sociospro.users.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import static com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode.*;
import static com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode.SHAREHOLDER_ASSOCIATED_SUCCESS;

@Service
@AllArgsConstructor
public class ShareholderService {

    private final ShareholderRepository shareholderRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    @Transactional
    public ShareholderResponseDTO registerShareholder(Long companyId, ShareholderRequestDTO dto) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException(COMPANY_NOT_FOUND,
                        "This company doesn't exists"));

        if (!company.isActive()){
            throw new ResourceDeactivatedException(COMPANY_DEACTIVATED,"This company is currently deactivated");
        }

        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new ResourceNotFoundException(USER_NOT_FOUND,
                        "This userId doesn't exists"));

        if (!user.isActive()){
            throw new ResourceDeactivatedException(USER_DEACTIVATED,"This user is currently deactivated");
        }

        if (shareholderRepository.existsByUserIdAndCompanyId(dto.userId(), companyId)){
            throw new ResourceDuplicatedException(DUPLICATED_SHAREHOLDER_RELATION,
                    "This shareholder already exists in this company");
        }

        if (dto.shares() > getCompanyAvailableShares(company)) {
            throw new BusinessValidationException(SHARES_EXCEED_AVAILABLE, "Requested shares exceed available company shares");
        }



        Shareholder shareholder = new Shareholder(user,company, dto.shares());
        Shareholder savedShareholder = shareholderRepository.save(shareholder);
        return new ShareholderResponseDTO(savedShareholder.getId(),
                savedShareholder.getUser().getId(),
                savedShareholder.getCompany().getId(),
                savedShareholder.getShares(),
                savedShareholder.isActive(),
                SHAREHOLDER_ASSOCIATED_SUCCESS,
                "Shareholder has been associated successfully");
    }

    private Long getCompanyAvailableShares(Company company) {
    Long usedShares = shareholderRepository.sumActiveSharesByCompanyId(company.getId());
    return company.getTotalShares() - usedShares;
}
}
