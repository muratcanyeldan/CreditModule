package com.muratcan.yeldan.creditmodule.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LoanPayRequestDto(
        @NotNull(message = "Loan ID cannot be null")
        Long loanId,

        @NotNull(message = "Payment amount cannot be null")
        @Min(value = 0, message = "Payment amount must be a positive number")
        BigDecimal amount) {
}
