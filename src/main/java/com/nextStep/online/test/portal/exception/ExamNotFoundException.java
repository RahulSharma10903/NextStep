package com.nextStep.online.test.portal.exception;

import org.springframework.http.HttpStatus;

public class ExamNotFoundException extends ResourceNotFoundException {
    public ExamNotFoundException(HttpStatus httpStatus, String message) {
        super(httpStatus, message);
    }
}
