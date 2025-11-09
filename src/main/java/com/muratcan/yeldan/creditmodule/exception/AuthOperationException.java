package com.muratcan.yeldan.creditmodule.exception;

public class AuthOperationException extends BusinessRuleViolationException {
    public AuthOperationException(String message) {
        super(message);
    }
}
