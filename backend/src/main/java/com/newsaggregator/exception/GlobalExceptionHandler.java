package com.newsaggregator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage();
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        if ("Invalid credentials".equals(message)) {
            status = HttpStatus.UNAUTHORIZED; // 401
        } else if ("Email already in use".equals(message)) {
            status = HttpStatus.BAD_REQUEST; // 400
        } else if ("User not found".equals(message)) {
            status = HttpStatus.NOT_FOUND; // 404
        } else if ("Article not found".equals(message)) {
            status = HttpStatus.NOT_FOUND; // 404
        }

        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
