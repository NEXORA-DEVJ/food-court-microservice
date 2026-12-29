package com.pragma.foodcourt.domain.exception;

public class OrderInProcessException extends ResourceAlreadyExistsException {

    public OrderInProcessException(String message) {
        super(message);
    }
}