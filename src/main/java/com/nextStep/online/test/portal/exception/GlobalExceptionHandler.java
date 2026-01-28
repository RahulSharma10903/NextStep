package com.nextStep.online.test.portal.exception;

import com.nextStep.online.test.portal.constant.ErrorMessage;
import com.nextStep.online.test.portal.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidFileFormatException.class)
    public ResponseEntity<ApiResponse<?>> invalidFileFormatExceptionHandler(InvalidFileFormatException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(CandidateAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<?>> candidateAlreadyExistsExceptionHandler(CandidateAlreadyExistsException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(CandidateNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> candidateNotFoundExceptionHandler(CandidateNotFoundException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(ConfigurationKeyException.class)
    public ResponseEntity<ApiResponse<?>> configurationKeyExceptionHandler(ConfigurationKeyException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(EmailAddressException.class)
    public ResponseEntity<ApiResponse<?>> emailAddressExceptionHandler(EmailAddressException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(ExamAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<?>> examAlreadyExistsExceptionHandler(ExamAlreadyExistsException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(ExamAlreadyTakenException.class)
    public ResponseEntity<ApiResponse<?>> examAlreadyTakenExceptionHandler(ExamAlreadyTakenException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(ExamNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> examNotFoundExceptionHandler(ExamNotFoundException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(ExamTimeException.class)
    public ResponseEntity<ApiResponse<?>> examTimeExceptionHandler(ExamTimeException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<?>> invalidCredentialsExceptionHandler(InvalidCredentialsException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(InvalidVerificationLinkException.class)
    public ResponseEntity<ApiResponse<?>> invalidVerificationLinkExceptionHandler(InvalidVerificationLinkException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(NoQuestionCategoryException.class)
    public ResponseEntity<ApiResponse<?>> noQuestionCategoryExceptionHandler(NoQuestionCategoryException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> categoryNotFoundExceptionHandler(CategoryNotFoundException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(QuestionFileProcessingException.class)
    public ResponseEntity<ApiResponse<?>> questionFileProcessingExceptionHandler(QuestionFileProcessingException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(CategoryAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<?>> categoryAlreadyExistsExceptionHandler(CategoryAlreadyExistsException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(PDFFileException.class)
    public ResponseEntity<ApiResponse<?>> pdfFileException(PDFFileException e) {
        return ResponseEntity.status(e.getHttpStatus())
                .body(ApiResponse.create()
                        .setStatusCode(e.getHttpStatus().value())
                        .setStatus(e.getHttpStatus())
                        .setMessage(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> genericExceptionHandler(Exception e) {
        log.error("Error: {}",e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.create()
                        .setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .setStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                        .setMessage(ErrorMessage.SOMETHING_WENT_WRONG));
    }

}
