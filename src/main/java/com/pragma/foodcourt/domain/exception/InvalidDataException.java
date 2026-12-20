package com.pragma.foodcourt.domain.exception;

public abstract class InvalidDataException extends DomainException {

    protected InvalidDataException(String message) {
        super(message);
    }
}