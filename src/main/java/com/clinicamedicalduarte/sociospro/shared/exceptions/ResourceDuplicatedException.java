package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class ResourceDuplicatedException extends ApiException {

    public ResourceDuplicatedException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public ResourceDuplicatedException(String message) {
        super(ErrorCode.BAD_REQUEST, message);
    }
}
