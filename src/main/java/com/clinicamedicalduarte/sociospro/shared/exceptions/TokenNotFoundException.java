package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class TokenNotFoundException extends ApiException {

    public TokenNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public TokenNotFoundException(String message) {
        super(ErrorCode.AUTH_TOKEN_NOT_FOUND, message);
    }
}
