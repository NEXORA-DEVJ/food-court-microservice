package com.pragma.foodcourt.domain.exception;

public class ExternalServiceException extends RuntimeException{

    public ExternalServiceException(String message){

        super(message);
    }
}
