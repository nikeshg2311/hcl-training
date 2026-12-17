package com.hcl.students.error;

import com.hcl.students.dto.ApiError;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.TreeMap;

@ControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new TreeMap<>();
        ex.getFieldErrors().forEach(error -> {
            String field = error.getField().equals("anyFieldPresent") ? "body" : error.getField();
            errors.putIfAbsent(field, error.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(new ApiError(400, "Validation failed", errors));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> body() {
        return ResponseEntity.badRequest().body(new ApiError(400, "Invalid request body",
                Map.of("body", "Check JSON syntax, field names, types and null values")));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiError> id() {
        return ResponseEntity.badRequest().body(new ApiError(400, "Invalid student ID",
                Map.of("id", "Use an integer")));
    }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<ApiError> missing(NoSuchElementException ex) {
        return ResponseEntity.status(404).body(new ApiError(404, ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> duplicate() {
        return ResponseEntity.status(409).body(new ApiError(409, "Email already registered",
                Map.of("email", "Use a unique email address")));
    }
}
