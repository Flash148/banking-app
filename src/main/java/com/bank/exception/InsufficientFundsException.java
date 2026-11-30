package com.bank.exception;

public class InsufficientFundsException extends InvalidTransactionException {
    public InsufficientFundsException(String message) {
        super(message);
    }
    
}
