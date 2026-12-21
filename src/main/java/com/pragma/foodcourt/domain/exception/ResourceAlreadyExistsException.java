package com.pragma.foodcourt.domain.exception;

public abstract class ResourceAlreadyExistsException extends DomainException {

    protected ResourceAlreadyExistsException(String message) {
        super(message);
    }
}