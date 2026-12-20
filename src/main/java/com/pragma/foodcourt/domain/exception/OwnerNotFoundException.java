package com.pragma.foodcourt.domain.exception;

public class OwnerNotFoundException extends ResourceNotFoundException {

    public OwnerNotFoundException(String message) {
        super(message);
    }
}