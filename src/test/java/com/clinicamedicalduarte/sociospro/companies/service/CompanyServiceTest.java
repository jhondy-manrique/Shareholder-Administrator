package com.clinicamedicalduarte.sociospro.companies.service;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.companies.record.CompanyRequestDTO;
import com.clinicamedicalduarte.sociospro.companies.record.RegisterCompanyResponseDTO;
import com.clinicamedicalduarte.sociospro.companies.repository.CompanyRepository;
import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import com.clinicamedicalduarte.sociospro.shared.constants.SuccessCode;
import com.clinicamedicalduarte.sociospro.shared.exceptions.ResourceDuplicatedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void registerCompanyHandlesNullOptionalsAndReturnsCreatedResponse() {
        CompanyRequestDTO dto = new CompanyRequestDTO(
                "  Clínica Medical Duarte S.A.  ",
                " 900123456-7 ",
                1000000L,
                null,
                "   ",
                null
        );

        when(companyRepository.existsByNameIgnoreCase("Clínica Medical Duarte S.A.")).thenReturn(false);
        when(companyRepository.existsByTaxIdIgnoreCase("900123456-7")).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        RegisterCompanyResponseDTO response = companyService.registerCompany(dto);

        assertEquals(1L, response.id());
        assertEquals("Clínica Medical Duarte S.A.", response.name());
        assertEquals("900123456-7", response.taxId());
        assertEquals(1000000L, response.totalShares());
        assertNull(response.address());
        assertNull(response.phone());
        assertNull(response.email());
        assertEquals(SuccessCode.COMPANY_CREATED_SUCCESS, response.code());
    }

    @Test
    void registerCompanyThrowsSpecificErrorCodesOnDuplicates() {
        CompanyRequestDTO dto = new CompanyRequestDTO(
                "Inversiones CMD",
                "900123456-7",
                500L,
                "Calle 10",
                "3001234567",
                "INFO@CMD.COM"
        );

        when(companyRepository.existsByNameIgnoreCase("Inversiones CMD")).thenReturn(true);
        ResourceDuplicatedException dupName = assertThrows(
                ResourceDuplicatedException.class,
                () -> companyService.registerCompany(dto)
        );
        assertEquals(ErrorCode.COMPANY_NAME_EXISTS, dupName.getErrorCode());

        when(companyRepository.existsByNameIgnoreCase("Inversiones CMD")).thenReturn(false);
        when(companyRepository.existsByTaxIdIgnoreCase("900123456-7")).thenReturn(true);
        ResourceDuplicatedException dupTaxId = assertThrows(
                ResourceDuplicatedException.class,
                () -> companyService.registerCompany(dto)
        );
        assertEquals(ErrorCode.COMPANY_TAX_ID_EXISTS, dupTaxId.getErrorCode());
    }
}
