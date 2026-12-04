package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(ErrorCode code, String message) {
        super(code, message);
    }
}
