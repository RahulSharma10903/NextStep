package com.nextStep.online.test.portal.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CandidateAlreadyExistsException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final String message;

    public CandidateAlreadyExistsException(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
