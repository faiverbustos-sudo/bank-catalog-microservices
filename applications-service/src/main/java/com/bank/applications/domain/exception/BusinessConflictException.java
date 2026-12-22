package com.bank.applications.domain.exception;

public class BusinessConflictException extends RuntimeException {
    public BusinessConflictException(String message) { super(message); }
}