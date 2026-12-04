package com.pragma.foodcourt.domain.exception;

public class OwnerNotFoundException extends RuntimeException{

    public OwnerNotFoundException(String message){

        super(message);
    }
}
