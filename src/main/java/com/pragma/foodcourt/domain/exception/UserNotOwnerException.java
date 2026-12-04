package com.pragma.foodcourt.domain.exception;

public class UserNotOwnerException extends RuntimeException{

    public UserNotOwnerException(String message){

        super(message);
    }
}
