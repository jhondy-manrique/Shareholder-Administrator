package com.clinicamedicalduarte.sociospro.shareholders.repository;

import com.clinicamedicalduarte.sociospro.shareholders.entity.Shareholder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface ShareholderRepository extends JpaRepository<Shareholder, Long> {

    boolean existsByUserIdAndCompanyId(Long userId, Long companyId);


    @Query("SELECT COALESCE(SUM(s.shares), 0) FROM Shareholder s WHERE s.company.id = :companyId AND s.isActive = true")
    Long sumActiveSharesByCompanyId(@Param("companyId") Long companyId);
}
