package com.elara.spring.app.bankapp.exceptions;

public class DestinationAccountNotFound extends RuntimeException{
    public DestinationAccountNotFound(String message) {
        super(message);
    }
}
