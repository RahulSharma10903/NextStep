package com.nextStep.online.test.portal.dto;

import io.programmers.online.test.portal.exception.ValidationErrors;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ApiResponse<T> {
    private int statusCode = 200;
    private HttpStatus status = HttpStatus.OK;
    private T data;
    private String message;
    private List<ValidationErrors> errors;

    public static <T> ApiResponse<T> create() {
        return new ApiResponse<>();
    }

    public ApiResponse<T> setStatusCode(int statusCode) {
        this.statusCode = statusCode;
        return this;
    }

    public ApiResponse<T> setStatus(HttpStatus status) {
        this.status = status;
        return this;
    }

    public ApiResponse<T> setData(T data) {
        this.data = data;
        return this;
    }

    public ApiResponse<T> setMessage(String message) {
        this.message = message;
        return this;
    }

    public ApiResponse<T> setErrors(List<ValidationErrors> errors) {
        this.errors = errors;
        return this;
    }

}
