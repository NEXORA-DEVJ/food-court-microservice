package com.pragma.foodcourt.domain.exception;

public abstract class ForbiddenOperationException extends DomainException {

    protected ForbiddenOperationException(String message) {
        super(message);
    }
}