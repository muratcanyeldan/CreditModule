package com.muratcan.yeldan.creditmodule.exception;

import java.math.BigDecimal;

public class CreditLimitExceededException extends BusinessRuleViolationException {
    public CreditLimitExceededException(BigDecimal limit, BigDecimal used) {
        super("Used credit (" + used + ") cannot exceed total credit limit (" + limit + ")");
    }
}

