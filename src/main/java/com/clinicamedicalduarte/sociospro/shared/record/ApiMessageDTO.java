package com.clinicamedicalduarte.sociospro.shared.record;

/**
 * Respuesta generica para endpoints de accion que solo devuelven confirmacion (ej. logout).
 */
public record ApiMessageDTO(
        String code,
        String message
) {
}
