package com.pragma.foodcourt.domain.exception;

public class IncorrectOrderPinException extends InvalidDataException {

    public IncorrectOrderPinException(String message) {
        super(message);
    }
}