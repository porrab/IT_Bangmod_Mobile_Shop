package com.example.backend.exceptions;

public class JWTExpiredException extends JWTException {
    public JWTExpiredException(String message) {
        super(message);
    }
}
