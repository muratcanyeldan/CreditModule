package com.muratcan.yeldan.creditmodule.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanInstallmentDto(
        Long id,
        Long loanId,
        BigDecimal amount,
        BigDecimal paidAmount,
        LocalDate dueDate,
        LocalDate paymentDate,
        boolean isPaid
) {
}