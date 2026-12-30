package com.pragma.foodcourt.domain.exception;

public class NotOrderClientException extends ForbiddenOperationException {

    public NotOrderClientException(String message) {
        super(message);
    }
}