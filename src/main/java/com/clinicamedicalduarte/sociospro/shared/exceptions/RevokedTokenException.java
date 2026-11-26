package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class RevokedTokenException extends ApiException {

    public RevokedTokenException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public RevokedTokenException(String message) {
        super(ErrorCode.AUTH_TOKEN_REVOKED, message);
    }
}
