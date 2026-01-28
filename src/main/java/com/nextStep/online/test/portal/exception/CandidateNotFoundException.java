package com.nextStep.online.test.portal.exception;

import org.springframework.http.HttpStatus;

public class CandidateNotFoundException extends ResourceNotFoundException {
    public CandidateNotFoundException(HttpStatus httpStatus, String message) {
        super(httpStatus, message);
    }
}
