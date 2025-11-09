package com.muratcan.yeldan.creditmodule.exception;


public class InvalidCreditOperationException extends BusinessRuleViolationException {
    public InvalidCreditOperationException(String message) {
        super(message);
    }
}
