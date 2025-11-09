package com.muratcan.yeldan.creditmodule.support;

import com.muratcan.yeldan.creditmodule.constant.Role;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanPayRequestDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static Customer customer(Long id, BigDecimal creditLimit, BigDecimal usedCreditLimit) {
        return Customer.builder()
                .id(id)
                .name("Test")
                .surname("User")
                .creditLimit(creditLimit)
                .usedCreditLimit(usedCreditLimit)
                .username("customer" + id)
                .password("password")
                .role(Role.CUSTOMER)
                .build();
    }

    public static Loan loan(Long id, Long customerId, BigDecimal amount, int installments, BigDecimal interestRate) {
        return Loan.builder()
                .id(id)
                .customerId(customerId)
                .loanAmount(amount)
                .numberOfInstallments(installments)
                .interestRate(interestRate)
                .isPaid(false)
                .build();
    }

    public static LoanInstallment installment(Long loanId, BigDecimal amount, LocalDate dueDate) {
        return LoanInstallment.builder()
                .loanId(loanId)
                .amount(amount)
                .paidAmount(BigDecimal.ZERO)
                .dueDate(dueDate)
                .isPaid(false)
                .build();
    }

    public static LoanCreateRequestDto loanCreateRequest(Long customerId,
                                                         BigDecimal amount,
                                                         BigDecimal interestRate,
                                                         int installments) {
        return new LoanCreateRequestDto(customerId, amount, interestRate, installments);
    }

    public static LoanPayRequestDto loanPayRequest(Long loanId, BigDecimal amount) {
        return new LoanPayRequestDto(loanId, amount);
    }
}
