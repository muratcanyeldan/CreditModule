package com.muratcan.yeldan.creditmodule.exception;

public class LoanInstallmentNotFoundException extends RuntimeException {
    public LoanInstallmentNotFoundException(Long loanId) {
        super("Loan Installment not found with given loan id: " + loanId);
    }
}
