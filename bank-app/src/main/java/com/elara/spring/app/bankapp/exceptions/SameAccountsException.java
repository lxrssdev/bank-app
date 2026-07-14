package com.elara.spring.app.bankapp.exceptions;

public class SameAccountsException extends RuntimeException{
    public SameAccountsException(String message) {
        super(message);
    }
}
