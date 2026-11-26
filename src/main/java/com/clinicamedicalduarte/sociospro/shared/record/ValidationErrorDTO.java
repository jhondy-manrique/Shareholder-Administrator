package com.clinicamedicalduarte.sociospro.shared.record;

/**
 * Detalle individual de error de validacion para un campo del formulario.
 */
public record ValidationErrorDTO(
        String code,
        String message
) {
}
