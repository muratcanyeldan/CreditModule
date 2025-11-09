package com.muratcan.yeldan.creditmodule.service;

import com.muratcan.yeldan.creditmodule.dto.LoanDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanPayRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.LoanPaymentResponseDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import com.muratcan.yeldan.creditmodule.exception.CreditLimitExceededException;
import com.muratcan.yeldan.creditmodule.exception.InvalidLoanPaymentException;
import com.muratcan.yeldan.creditmodule.mapper.LoanMapper;
import com.muratcan.yeldan.creditmodule.repository.LoanRepository;
import com.muratcan.yeldan.creditmodule.service.impl.LoanServiceImpl;
import com.muratcan.yeldan.creditmodule.specification.LoanSpecification;
import com.muratcan.yeldan.creditmodule.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceImplTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private LoanInstallmentService loanInstallmentService;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private LoanMapper loanMapper;
    @Mock
    private LoanSpecification loanSpecification;
    @Mock
    private AuthService authService;
    @InjectMocks
    private LoanServiceImpl loanService;

    @BeforeEach
    void setUp() {
        lenient().when(authService.canAccessCustomer(anyLong())).thenReturn(true);
    }

    @Test
    void createLoan_whenCustomerHasRemainingLimit_createsLoanAndInstallments() {
        Customer customer = TestDataFactory.customer(1L, new BigDecimal("10000"), BigDecimal.ZERO);
        LoanCreateRequestDto request = TestDataFactory.loanCreateRequest(customer.getId(),
                new BigDecimal("2000"), new BigDecimal("0.20"), 6);

        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan loan = invocation.getArgument(0);
            loan.setId(99L);
            return loan;
        });
        LoanDto expected = new LoanDto(99L, customer.getId(), request.amount(), request.numberOfInstallments(),
                request.interestRate(), null, false);
        when(loanMapper.toDto(any(Loan.class))).thenReturn(expected);

        LoanDto result = loanService.createLoan(request);

        assertThat(result).isEqualTo(expected);
        assertThat(customer.getUsedCreditLimit()).isEqualByComparingTo(request.amount());
        verify(loanInstallmentService).createLoanInstallments(request, 99L);
    }

    @Test
    void createLoan_whenCreditLimitInsufficient_throwsCreditLimitExceededException() {
        Customer customer = TestDataFactory.customer(1L, new BigDecimal("1000"), new BigDecimal("900"));
        LoanCreateRequestDto request = TestDataFactory.loanCreateRequest(customer.getId(),
                new BigDecimal("200"), new BigDecimal("0.15"), 6);
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);

        assertThatThrownBy(() -> loanService.createLoan(request))
                .isInstanceOf(CreditLimitExceededException.class);
        verify(loanRepository, never()).save(any(Loan.class));
        verify(loanInstallmentService, never()).createLoanInstallments(any(), any());
    }

    @Test
    void payLoan_whenExactAmountForTwoInstallmentsWithinWindow_marksInstallmentsPaid() {
        Customer customer = TestDataFactory.customer(1L, new BigDecimal("5000"), new BigDecimal("600"));
        Loan loan = TestDataFactory.loan(10L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LocalDate paymentDate = LocalDate.now();
        LoanInstallment first = TestDataFactory.installment(loan.getId(), new BigDecimal("100"), paymentDate);
        LoanInstallment second = TestDataFactory.installment(loan.getId(), new BigDecimal("100"), paymentDate);
        List<LoanInstallment> installments = new ArrayList<>(List.of(first, second));

        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(installments)
                .thenReturn(List.of());
        doNothing().when(loanInstallmentService).saveAll(any());
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), new BigDecimal("200"));

        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.paidInstallmentCount()).isEqualTo(2);
        assertThat(response.totalSpent()).isEqualByComparingTo("200");
        assertThat(response.paidCompletely()).isTrue();
        assertThat(customer.getUsedCreditLimit()).isEqualByComparingTo(new BigDecimal("400"));
        verify(loanRepository).save(loan);
        assertThat(first.isPaid()).isTrue();
        assertThat(second.isPaid()).isTrue();
        assertThat(first.getPaymentDate()).isEqualTo(paymentDate);
        assertThat(second.getPaymentDate()).isEqualTo(paymentDate);
    }

    @Test
    void payLoan_whenAmountLessThanSingleInstallment_leavesLoanUntouched() {
        Customer customer = TestDataFactory.customer(1L, new BigDecimal("5000"), new BigDecimal("1000"));
        Loan loan = TestDataFactory.loan(10L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LoanInstallment installment = TestDataFactory.installment(loan.getId(), new BigDecimal("300"), LocalDate.now());
        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of(installment))
                .thenReturn(List.of(installment));

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), new BigDecimal("100"));
        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.paidInstallmentCount()).isZero();
        assertThat(response.totalSpent()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(installment.isPaid()).isFalse();
        verify(loanRepository, never()).save(loan);
    }

    @Test
    void payLoan_whenAllInstallmentsAlreadyPaid_throwsInvalidLoanPaymentException() {
        Customer customer = TestDataFactory.customer(1L, new BigDecimal("5000"), new BigDecimal("0"));
        Loan loan = TestDataFactory.loan(10L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of());

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), new BigDecimal("100"));

        assertThatThrownBy(() -> loanService.payLoan(payRequest))
                .isInstanceOf(InvalidLoanPaymentException.class);
    }

    @Test
    void payLoan_whenInstallmentDueDateBeyondThreeMonths_isNotPaidEvenWithFunds() {
        Customer customer = TestDataFactory.customer(2L, new BigDecimal("5000"), new BigDecimal("600"));
        Loan loan = TestDataFactory.loan(20L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LocalDate paymentDate = LocalDate.now();
        LoanInstallment withinWindow = TestDataFactory.installment(loan.getId(), new BigDecimal("150"),
                paymentDate.plusMonths(1).withDayOfMonth(1));
        LoanInstallment beyondWindow = TestDataFactory.installment(loan.getId(), new BigDecimal("150"),
                paymentDate.plusMonths(4).withDayOfMonth(1));

        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of(withinWindow, beyondWindow))
                .thenReturn(List.of(beyondWindow));

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), new BigDecimal("500"));
        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.paidInstallmentCount()).isEqualTo(1);
        assertThat(beyondWindow.isPaid()).isFalse();
        assertThat(response.paidCompletely()).isFalse();
        verify(loanRepository, never()).save(loan);
    }

    @Test
    void payLoan_whenPayingEarly_appliesDiscountWithHalfDownRounding() {
        Customer customer = TestDataFactory.customer(3L, new BigDecimal("5000"), new BigDecimal("600"));
        Loan loan = TestDataFactory.loan(30L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LocalDate paymentDate = LocalDate.now();
        LocalDate dueDate = paymentDate.plusDays(5);
        LoanInstallment installment = TestDataFactory.installment(loan.getId(), new BigDecimal("500"), dueDate);
        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of(installment))
                .thenReturn(List.of());

        BigDecimal expectedDiscount = installment.getAmount()
                .multiply(new BigDecimal("0.001"))
                .multiply(BigDecimal.valueOf(DAYS.between(paymentDate, dueDate)))
                .setScale(2, RoundingMode.HALF_DOWN);
        BigDecimal expectedPayment = installment.getAmount().subtract(expectedDiscount);

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), expectedPayment);
        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.totalSpent()).isEqualByComparingTo(expectedPayment);
        assertThat(installment.getPaidAmount()).isEqualByComparingTo(expectedPayment);
        assertThat(installment.isPaid()).isTrue();
    }

    @Test
    void payLoan_whenPayingLate_appliesPenaltyWithHalfUpRounding() {
        Customer customer = TestDataFactory.customer(4L, new BigDecimal("5000"), new BigDecimal("600"));
        Loan loan = TestDataFactory.loan(40L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LocalDate paymentDate = LocalDate.now();
        LocalDate dueDate = paymentDate.minusDays(3);
        LoanInstallment installment = TestDataFactory.installment(loan.getId(), new BigDecimal("400"), dueDate);
        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of(installment))
                .thenReturn(List.of());

        BigDecimal expectedPenalty = installment.getAmount()
                .multiply(new BigDecimal("0.001"))
                .multiply(BigDecimal.valueOf(Math.abs(DAYS.between(paymentDate, dueDate))))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal expectedPayment = installment.getAmount().add(expectedPenalty);

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), expectedPayment);
        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.totalSpent()).isEqualByComparingTo(expectedPayment);
        assertThat(installment.getPaidAmount()).isEqualByComparingTo(expectedPayment);
        assertThat(installment.isPaid()).isTrue();
    }

    @Test
    void payLoan_whenAmountCoversOneAndHalfInstallments_paysOnlyWholeOnes() {
        Customer customer = TestDataFactory.customer(5L, new BigDecimal("5000"), new BigDecimal("900"));
        Loan loan = TestDataFactory.loan(50L, customer.getId(), new BigDecimal("1200"), 6, new BigDecimal("0.20"));
        LoanInstallment first = TestDataFactory.installment(loan.getId(), new BigDecimal("200"), LocalDate.now());
        LoanInstallment second = TestDataFactory.installment(loan.getId(), new BigDecimal("200"), LocalDate.now());

        when(loanRepository.findById(loan.getId())).thenReturn(Optional.of(loan));
        when(customerService.getCustomerEntity(customer.getId())).thenReturn(customer);
        when(loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId()))
                .thenReturn(List.of(first, second))
                .thenReturn(List.of(second));

        LoanPayRequestDto payRequest = TestDataFactory.loanPayRequest(loan.getId(), new BigDecimal("300"));
        LoanPaymentResponseDto response = loanService.payLoan(payRequest);

        assertThat(response.paidInstallmentCount()).isEqualTo(1);
        assertThat(first.isPaid()).isTrue();
        assertThat(second.isPaid()).isFalse();
        assertThat(response.totalSpent()).isEqualByComparingTo("200");
    }
}
