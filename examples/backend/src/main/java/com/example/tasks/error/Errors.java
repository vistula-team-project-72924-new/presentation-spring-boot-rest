package com.example.tasks.error;


import org.springframework.http.*;
import org.springframework.web.ErrorResponseException;

public final class Errors {
    public static ErrorResponseException of(HttpStatus status, String detail) {
        return new ErrorResponseException(status, ProblemDetail.forStatusAndDetail(status, detail), null);
    }
}
