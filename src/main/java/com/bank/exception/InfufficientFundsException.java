package com.bank.exception;

public class InfufficientFundsException extends InvalidTransactionException {
    public InfufficientFundsException(String message) {
        super(message);
    }
    
}
