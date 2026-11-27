package com.clinicamedicalduarte.sociospro.companies.repository;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByNameIgnoreCase(String name);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByTaxId(String taxId);

    boolean existsByAddressIgnoreCase(String address);

    boolean existsByPhone(String phone);
}
