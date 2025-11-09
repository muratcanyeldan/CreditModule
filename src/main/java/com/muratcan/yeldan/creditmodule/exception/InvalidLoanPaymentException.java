package com.muratcan.yeldan.creditmodule.exception;

public class InvalidLoanPaymentException extends BusinessRuleViolationException {
    public InvalidLoanPaymentException(String message) {
        super(message);
    }
}

