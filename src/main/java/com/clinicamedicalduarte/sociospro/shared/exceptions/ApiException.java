package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;
import lombok.Getter;

/**
 * Excepcion base de dominio que transporta un {@link ErrorCode} estable para i18n.
 */
@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;

    protected ApiException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
