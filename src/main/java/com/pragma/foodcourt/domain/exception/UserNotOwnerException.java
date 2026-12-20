package com.pragma.foodcourt.domain.exception;

public class UserNotOwnerException extends InvalidDataException {

    public UserNotOwnerException(String message) {
        super(message);
    }
}