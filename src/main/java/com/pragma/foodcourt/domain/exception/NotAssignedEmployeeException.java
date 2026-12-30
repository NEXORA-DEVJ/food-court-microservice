package com.pragma.foodcourt.domain.exception;

public class NotAssignedEmployeeException extends ForbiddenOperationException {

    public NotAssignedEmployeeException(String message) {
        super(message);
    }
}