package com.nextStep.online.test.portal.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class InvalidCredentialsException extends RuntimeException {
    private HttpStatus httpStatus;
    private String message;

    public InvalidCredentialsException(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
