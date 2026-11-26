package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class TooManyAttemptsException extends ApiException {

    public TooManyAttemptsException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public TooManyAttemptsException(String message) {
        super(ErrorCode.AUTH_TOO_MANY_ATTEMPTS, message);
    }
}
