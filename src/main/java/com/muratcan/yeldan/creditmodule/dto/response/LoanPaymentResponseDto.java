package com.muratcan.yeldan.creditmodule.dto.response;

import java.math.BigDecimal;

public record LoanPaymentResponseDto(Long loanId,
                                     int paidInstallmentCount,
                                     BigDecimal totalSpent,
                                     boolean paidCompletely) {
}
