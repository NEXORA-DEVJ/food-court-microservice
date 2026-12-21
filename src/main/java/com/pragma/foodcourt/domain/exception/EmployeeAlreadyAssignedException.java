package com.pragma.foodcourt.domain.exception;

public class EmployeeAlreadyAssignedException extends ResourceAlreadyExistsException {

    public EmployeeAlreadyAssignedException(String message) {
        super(message);
    }
}