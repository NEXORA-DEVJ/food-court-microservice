package com.pragma.foodcourt.domain.exception;

public class InvalidPaginationException extends InvalidDataException {

    public InvalidPaginationException(String message) {
        super(message);
    }
}