package com.clinicamedicalduarte.sociospro.shared.utils;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class StringUtils {

    public static String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

}
