package com.nextStep.online.test.portal.exception;

import org.springframework.http.HttpStatus;

public class CategoryNotFoundException extends ResourceNotFoundException {
    public CategoryNotFoundException(HttpStatus httpStatus, String message) {
        super(httpStatus, message);
    }
}
