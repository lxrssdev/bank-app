package com.elara.spring.app.bankapp.exceptions;

public class InvalidAmountException extends RuntimeException{
    public InvalidAmountException(String message){
        super(message);
    }
}
