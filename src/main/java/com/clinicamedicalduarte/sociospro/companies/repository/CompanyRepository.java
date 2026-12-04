package com.clinicamedicalduarte.sociospro.companies.repository;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long>, JpaSpecificationExecutor<Company> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByTaxIdIgnoreCase(String taxId);

    Page<Company> findAll(Specification<Company> specification,Pageable pageable );

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsByTaxIdIgnoreCaseAndIdNot(String taxId, Long id);


}
