package com.muratcan.yeldan.creditmodule.exception;

public class MissingCustomerIdException extends BusinessRuleViolationException {
    public MissingCustomerIdException() {
        super("Customer ID cannot be null");
    }
}
