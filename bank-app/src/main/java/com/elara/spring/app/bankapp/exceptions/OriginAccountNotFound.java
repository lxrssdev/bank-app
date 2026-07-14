package com.elara.spring.app.bankapp.exceptions;

public class OriginAccountNotFound extends RuntimeException{
    public OriginAccountNotFound(String message) {
        super(message);
    }
}
