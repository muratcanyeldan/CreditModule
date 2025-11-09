package com.muratcan.yeldan.creditmodule.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanDto(
        Long id,
        Long customerId,
        BigDecimal loanAmount,
        int numberOfInstallments,
        BigDecimal interestRate,
        LocalDateTime createDate,
        boolean isPaid
) {
}