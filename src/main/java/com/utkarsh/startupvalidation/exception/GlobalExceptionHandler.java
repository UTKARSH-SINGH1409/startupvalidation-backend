package com.utkarsh.startupvalidation.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> error = new HashMap<>();
        FieldError fieldError = ex.getBindingResult().getFieldError();
        error.put("message", fieldError != null ? fieldError.getDefaultMessage() : "Validation Failed");
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", "Method " + ex.getMethod() + " not allowed. Use " + String.join(", ", ex.getSupportedMethods()) + " instead.");
        return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        Map<String, String> error = new HashMap<>();
        
        // Check if it's the email unique constraint violation
        String msg = ex.getMostSpecificCause().getMessage();
        if (msg != null && msg.toLowerCase().contains("users_email_key")) {
            error.put("message", "Email already registered");
        } else {
            error.put("message", "A database conflict occurred. Please check your inputs.");
        }
        
        return new ResponseEntity<>(error, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        String message = ex.getMessage();
        error.put("message", message);
        
        HttpStatus status = HttpStatus.BAD_REQUEST;
        
        if (message != null) {
            String lowerMsg = message.toLowerCase();
            if (lowerMsg.contains("not found")) {
                status = HttpStatus.NOT_FOUND;
            } else if (lowerMsg.contains("unauthorized") || lowerMsg.contains("invalid password")) {
                status = HttpStatus.UNAUTHORIZED;
            } else if (lowerMsg.contains("access is denied")) {
                status = HttpStatus.FORBIDDEN;
            }
        }
        
        // Prevent leaking internal NPE messages or similar internal runtime errors
        if (ex instanceof NullPointerException || message == null || message.contains("java.lang") || message.contains("java.util")) {
            error.put("message", "An unexpected internal error occurred.");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        ex.printStackTrace();

        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", "Something Went Wrong. Please try again later.");
        
        // Log the actual error internally (could use SLF4J here)
        System.err.println("Unhandled Exception: " + ex.getMessage());
        
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}