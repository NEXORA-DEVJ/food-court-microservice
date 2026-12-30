package com.pragma.foodcourt.domain.exception;

public abstract class InvalidDataException extends RuntimeException {

    protected InvalidDataException(String message) {
        super(message);
    }
}