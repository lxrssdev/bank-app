package com.elara.spring.app.bankapp.exceptions;

public class ConcurrentTransactionException extends RuntimeException{
    public ConcurrentTransactionException(String message) {
        super(message);
    }
}
