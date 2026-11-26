package com.invex.employees.exception;

public class InvalidEmployeeRequestException extends RuntimeException {
    public InvalidEmployeeRequestException(String message) { super(message); }
}
