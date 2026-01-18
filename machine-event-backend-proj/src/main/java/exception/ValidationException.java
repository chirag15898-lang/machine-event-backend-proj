package com.chiragkhamparia.machine_event_backend_proj.exception;

public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}

