package com.nextStep.online.test.portal.exception;

import org.springframework.http.HttpStatus;

public class ConfigurationKeyException extends ResourceNotFoundException {
    public ConfigurationKeyException(HttpStatus httpStatus, String message) {
        super(httpStatus, message);
    }
}
