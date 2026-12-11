package com.clinicamedicalduarte.sociospro.shared.exceptions;

import com.clinicamedicalduarte.sociospro.shared.constants.ErrorCode;

public class ResourceDeactivatedException extends ApiException {
    public ResourceDeactivatedException(ErrorCode code,String message) {
        super(code,message);
    }
}
