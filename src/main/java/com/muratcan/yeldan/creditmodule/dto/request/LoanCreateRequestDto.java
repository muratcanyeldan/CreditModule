package com.muratcan.yeldan.creditmodule.dto.request;

import com.muratcan.yeldan.creditmodule.annotation.ValidInstallmentCount;
import com.muratcan.yeldan.creditmodule.annotation.ValidInterestRate;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LoanCreateRequestDto(
        @NotNull(message = "Customer ID cannot be null")
        Long customerId,

        @NotNull(message = "Loan amount cannot be null")
        @Min(value = 1, message = "Loan amount must be greater than 0")
        BigDecimal amount,

        @NotNull(message = "Interest rate cannot be null")
        @ValidInterestRate
        BigDecimal interestRate,

        @NotNull(message = "Number of installments cannot be null")
        @ValidInstallmentCount
        int numberOfInstallments) {
}
