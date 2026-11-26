package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

/**
 * Excepcion para reglas de validacion de negocio (HTTP 400) con codigo estable i18n.
 */
public class BusinessValidationException extends ApiException {

    public BusinessValidationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
