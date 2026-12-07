package com.clinicamedicalduarte.sociospro.users.utils;

import com.clinicamedicalduarte.sociospro.users.entity.User;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor
public class UserSpecificationUtil {

    public static Specification<User> withFilter(String search, Boolean isActive){
        return Specification.where(hasSearch(search)).and(hasIsActive(isActive));
    }

    private static Specification<User> hasIsActive(Boolean isActive) {
        return ((root, query, cb) -> {
            if (isActive == null){
                return null;
            }
            return cb.equal(root.get("isActive"), isActive);
        } );
    }

    private static Specification<User> hasSearch(String search) {
        if (search == null){
            return null;
        }
        String pattern = '%' + search.toLowerCase() + '%';
        return ((root, query, cb) -> cb.or(cb.like(cb.lower(root.get("username")), pattern),
                cb.like(cb.lower(root.get("email")), pattern)));
    }
}
