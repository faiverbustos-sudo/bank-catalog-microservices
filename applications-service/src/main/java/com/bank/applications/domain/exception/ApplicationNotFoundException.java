package com.bank.applications.domain.exception;

public class ApplicationNotFoundException extends RuntimeException {
    public ApplicationNotFoundException(String message) { super(message); }
}