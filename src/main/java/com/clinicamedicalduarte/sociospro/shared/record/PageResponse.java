package com.clinicamedicalduarte.sociospro.shared.record;
import java.util.List;

public record PageResponse<T>(
        List<T> content,
        Long totalElements,
        int size,
        int totalPages,
        int number
) {
}
