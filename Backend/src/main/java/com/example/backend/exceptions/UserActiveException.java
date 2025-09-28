package com.example.backend.exceptions;

public class UserActiveException extends  RuntimeException{
    public UserActiveException(String exception){
        super(exception);
    }
}
