package com.muratcan.yeldan.creditmodule.repository;

import com.muratcan.yeldan.creditmodule.AbstractIntegrationTest;
import com.muratcan.yeldan.creditmodule.constant.Role;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LoanInstallmentRepositoryIT extends AbstractIntegrationTest {

    @Autowired
    private LoanInstallmentRepository loanInstallmentRepository;
    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findAllByLoanId_returnsEveryInstallmentOfLoan() {
        Loan loan = persistLoan();
        LoanInstallment first = persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(1), false);
        LoanInstallment second = persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(2), false);
        LoanInstallment third = persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(3), true);

        List<LoanInstallment> installments = loanInstallmentRepository.findAllByLoanId(loan.getId());

        assertThat(installments)
                .extracting(LoanInstallment::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId(), third.getId());
    }

    @Test
    void findAllByLoanIdAndIsPaidFalseOrderByDueDate_returnsSortedOpenInstallments() {
        Loan loan = persistLoan();
        persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(1), true);
        LoanInstallment unpaidSooner = persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(2), false);
        LoanInstallment unpaidLater = persistInstallment(loan, new BigDecimal("100"), LocalDate.now().plusMonths(3), false);

        List<LoanInstallment> installments = loanInstallmentRepository
                .findAllByLoanIdAndIsPaidFalseOrderByDueDate(loan.getId());

        assertThat(installments)
                .hasSize(2)
                .extracting(LoanInstallment::getDueDate)
                .containsExactly(unpaidSooner.getDueDate(), unpaidLater.getDueDate());
        assertThat(installments).allMatch(installment -> !installment.isPaid());
    }

    private Loan persistLoan() {
        Customer customer = Customer.builder()
                .name("Repo")
                .surname("Test")
                .creditLimit(new BigDecimal("5000"))
                .usedCreditLimit(BigDecimal.ZERO)
                .username("repo-user")
                .password("secret")
                .role(Role.CUSTOMER)
                .build();
        entityManager.persist(customer);
        entityManager.flush();

        Loan loan = Loan.builder()
                .customerId(customer.getId())
                .loanAmount(new BigDecimal("1000"))
                .numberOfInstallments(6)
                .interestRate(new BigDecimal("0.2"))
                .isPaid(false)
                .build();
        entityManager.persist(loan);
        entityManager.flush();
        return loan;
    }

    private LoanInstallment persistInstallment(Loan loan, BigDecimal amount, LocalDate dueDate, boolean paid) {
        LoanInstallment installment = LoanInstallment.builder()
                .loanId(loan.getId())
                .amount(amount)
                .dueDate(dueDate)
                .isPaid(paid)
                .paidAmount(paid ? amount : BigDecimal.ZERO)
                .build();
        entityManager.persist(installment);
        entityManager.flush();
        return installment;
    }
}
