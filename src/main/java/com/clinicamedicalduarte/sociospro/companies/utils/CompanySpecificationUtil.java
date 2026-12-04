package com.clinicamedicalduarte.sociospro.companies.utils;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;


@NoArgsConstructor
public final class CompanySpecificationUtil {

    public static Specification<Company> withFilter(String search, Boolean status){
        return Specification
                .where(hasSearchSpecification(search))
                .and(hasActiveSpecification(status));
    }

    private static Specification<Company> hasSearchSpecification(String search){
        return (root, query, cb) -> {
            if (search == null){
                return null;
            }
            String pattern = '%' + search.toLowerCase() + '%';
            return cb.or(cb.like(cb.lower(root.get("name")) , pattern),
                    cb.like(cb.lower(root.get("taxId")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern));
        };
    }

    private static Specification<Company> hasActiveSpecification(Boolean status){
        return ((root, query, cb) -> {
            if (status == null) {
                return null;
            }
            return cb.equal(root.get("isActive"), status);
        } );
    }

}
