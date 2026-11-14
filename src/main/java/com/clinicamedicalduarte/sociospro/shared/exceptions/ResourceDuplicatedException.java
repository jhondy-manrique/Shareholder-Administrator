package com.clinicamedicalduarte.sociospro.shared.exceptions;

public class ResourceDuplicatedException extends RuntimeException{
    public ResourceDuplicatedException(String message){
        super(message);
    }
}
