package com.elara.spring.app.bankapp.exceptions;

public class InactiveAccountException extends RuntimeException{
    public InactiveAccountException(String message) {
        super(message);
    }
}
