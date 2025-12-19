package com.example.auth.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice //specialization of ControllerAdvice and ResponseBody annotation
//It designates this class as a global handler for exceptions throughout the entire application's controller layer.

public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> runtimeErrorHandler(RuntimeException exception){
        ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                exception.getMessage()
                );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);

    }
}
