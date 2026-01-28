package com.nextStep.online.test.portal.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@AllArgsConstructor
public class PDFFileException extends RuntimeException {
    private final HttpStatus httpStatus;
    private final String message;
}
