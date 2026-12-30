package com.pragma.foodcourt.domain.exception;

public abstract class ResourceAlreadyExistsException extends RuntimeException {

    protected ResourceAlreadyExistsException(String message) {
        super(message);
    }
}