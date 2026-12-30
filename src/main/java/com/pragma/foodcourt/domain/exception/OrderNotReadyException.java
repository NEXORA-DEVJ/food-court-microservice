package com.pragma.foodcourt.domain.exception;

public class OrderNotReadyException extends ResourceAlreadyExistsException {

    public OrderNotReadyException(String message) {
        super(message);
    }
}