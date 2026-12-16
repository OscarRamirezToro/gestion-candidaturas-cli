package com.dam.jobtrack.exception;

public class IaException extends Exception {

    public IaException(String message) {
        super(message);
    }

    public IaException(String message, Throwable cause) {
        super(message, cause);
    }
}