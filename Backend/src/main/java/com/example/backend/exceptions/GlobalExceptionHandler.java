package com.example.backend.exceptions;

import com.example.backend.dtos.ErrorDetail;
import com.example.backend.exceptions.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // --- JWT / Login / User Active exceptions: only HTTP status, no body ---
    @ExceptionHandler({JWTInvalidException.class, JWTExpiredException.class, LoginException.class})
    public ResponseEntity<Void> handleUnauthorizedExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @ExceptionHandler(UserActiveException.class)
    public ResponseEntity<Void> handleForbiddenException(UserActiveException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    // --- Resource Not Found ---
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Void> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // --- Validation Exception: return field errors ---
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }

    // --- Bad Request Exceptions ---
    @ExceptionHandler({IllegalArgumentException.class, MissingServletRequestParameterException.class, DeleteException.class})
    public ResponseEntity<Void> handleBadRequestExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    // --- Conflict ---
    @ExceptionHandler(EmailConflictException.class)
    public ResponseEntity<Void> handleConflictException(EmailConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    // --- Generic Internal Server Error ---
    @ExceptionHandler({CreateException.class, UpdateException.class, Exception.class})
    public ResponseEntity<Void> handleServerError(Exception ex) {
        ex.printStackTrace(); // optional logging
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDetail> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
        ErrorDetail errorDetail = new ErrorDetail(
                Instant.now(),
                HttpStatus.UNAUTHORIZED.value(), // 401
                "Unauthorized",
                "Email or Password is incorrect",
                request.getRequestURI()
        );
        return new ResponseEntity<>(errorDetail, HttpStatus.UNAUTHORIZED);
    }
}