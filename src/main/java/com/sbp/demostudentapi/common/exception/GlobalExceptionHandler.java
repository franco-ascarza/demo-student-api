package com.sbp.demostudentapi.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidationException(WebExchangeBindException ex) {
        List<ValidationErrorResponse.FieldErrorItem> errors = new ArrayList<>();

        ex.getFieldErrors().forEach(fieldError -> errors.add(new ValidationErrorResponse.FieldErrorItem(fieldError.getField(), fieldError.getDefaultMessage(), fieldError.getRejectedValue())));

        ex.getGlobalErrors().forEach(ge -> errors.add(new ValidationErrorResponse.FieldErrorItem(ge.getObjectName(), ge.getDefaultMessage(), null)));

        ValidationErrorResponse body = new ValidationErrorResponse("Validation failed", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({ServerWebInputException.class})
    public ResponseEntity<Object> handleServerWebInput(ServerWebInputException ex) {
        Throwable cause = ex.getCause();
        String detail = cause != null ? cause.getMessage() : ex.getReason();
        String message = detail == null ? "Can't pass a string as an age" : detail.substring(detail.indexOf(":"));
        var body = Map.of("message", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(RedundantStudentException.class)
    public ResponseEntity<RedundantStudentErrorResponse> handleRedundantStudent(RedundantStudentException ex) {
        RedundantStudentErrorResponse studentErrorResponse = new RedundantStudentErrorResponse("Duplicated student not allowed", ex.getStudentId() + " id student already exists");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(studentErrorResponse);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handleRuntime(RuntimeException ex) {
        var body = Map.of("message", "Unexpected error occured", "technical description", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}