package com.pragma.foodcourt.domain.exception;

public class ClientNotFoundException extends ResourceNotFoundException {

    public ClientNotFoundException(String message) {
        super(message);
    }
}