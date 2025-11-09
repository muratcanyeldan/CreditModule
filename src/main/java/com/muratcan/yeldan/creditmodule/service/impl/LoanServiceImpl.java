package com.muratcan.yeldan.creditmodule.service.impl;

import com.muratcan.yeldan.creditmodule.dto.LoanDto;
import com.muratcan.yeldan.creditmodule.dto.LoanFilterDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanPayRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.LoanPaymentResponseDto;
import com.muratcan.yeldan.creditmodule.entity.Customer;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import com.muratcan.yeldan.creditmodule.exception.CreditLimitExceededException;
import com.muratcan.yeldan.creditmodule.exception.InvalidLoanPaymentException;
import com.muratcan.yeldan.creditmodule.exception.LoanNotFoundException;
import com.muratcan.yeldan.creditmodule.mapper.LoanMapper;
import com.muratcan.yeldan.creditmodule.repository.LoanRepository;
import com.muratcan.yeldan.creditmodule.service.AuthService;
import com.muratcan.yeldan.creditmodule.service.CustomerService;
import com.muratcan.yeldan.creditmodule.service.LoanInstallmentService;
import com.muratcan.yeldan.creditmodule.service.LoanService;
import com.muratcan.yeldan.creditmodule.specification.LoanSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import static java.time.temporal.ChronoUnit.DAYS;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private static final BigDecimal priceMultiplier = new BigDecimal("0.001");
    private final CustomerService customerService;
    private final LoanInstallmentService loanInstallmentService;
    private final LoanRepository loanRepository;
    private final LoanMapper mapper;
    private final LoanSpecification loanSpecification;
    private final AuthService authService;

    @Override
    @Transactional
    public LoanDto createLoan(LoanCreateRequestDto loanCreateRequestDto) {

        Customer customer = customerService.getCustomerEntity(loanCreateRequestDto.customerId());

        BigDecimal loanAmount = loanCreateRequestDto.amount();

        checkCustomerCreditLimit(customer, loanAmount);
        customer.addToUsedCreditLimit(loanAmount);

        Loan loan = Loan.builder()
                .customerId(customer.getId())
                .loanAmount(loanAmount)
                .numberOfInstallments(loanCreateRequestDto.numberOfInstallments())
                .interestRate(loanCreateRequestDto.interestRate())
                .isPaid(false)
                .build();

        Loan createdLoan = loanRepository.save(loan);

        loanInstallmentService.createLoanInstallments(loanCreateRequestDto, createdLoan.getId());

        return mapper.toDto(createdLoan);
    }

    @Override
    public List<LoanDto> listLoansOfCustomer(Long customerId, Integer numberOfInstallments, Boolean isPaid) {
        LoanFilterDto loanFilterDto = new LoanFilterDto(customerId, numberOfInstallments, isPaid);
        List<Loan> loanList = loanRepository.findAll(loanSpecification.getFilter(loanFilterDto));
        return mapper.toDtoList(loanList);
    }

    @Override
    @Transactional
    public LoanPaymentResponseDto payLoan(LoanPayRequestDto loanPayRequestDto) {
        Loan loan = loanRepository.findById(loanPayRequestDto.loanId())
                .orElseThrow(() -> new LoanNotFoundException(loanPayRequestDto.loanId()));

        if (!authService.canAccessCustomer(loan.getCustomerId())) {
            log.info("Customer is not authorized to pay loan. customerId = {}", loan.getCustomerId());
            throw new AccessDeniedException("Customer can not pay this loan");
        }

        Customer customer = customerService.getCustomerEntity(loan.getCustomerId());

        List<LoanInstallment> unPaidLoanInstallmentList = loanInstallmentService.getNotPaidInstallmentsOfLoanEntity(loan.getId());

        if (unPaidLoanInstallmentList.isEmpty()) {
            log.info("Loan has been fully paid for loanId = {}", loan.getId());
            throw new InvalidLoanPaymentException("Loan is already fully paid.");
        }

        BigDecimal receivedPayment = loanPayRequestDto.amount();
        LocalDate paymentDate = LocalDate.now();
        LocalDate maxDueDate = paymentDate.plusMonths(3).withDayOfMonth(1);
        int paidInstallmentCount = 0;
        BigDecimal totalSpent = BigDecimal.ZERO;

        for (LoanInstallment installment : unPaidLoanInstallmentList) {

            BigDecimal installmentAmount = installment.getAmount();
            LocalDate dueDate = installment.getDueDate();

            BigDecimal adjustedInstallmentAmount = getInstallmentPaymentAmount(paymentDate, installmentAmount, dueDate);

            boolean within3Months = !dueDate.isAfter(maxDueDate);
            boolean canAfford = receivedPayment.compareTo(adjustedInstallmentAmount) >= 0;

            if (within3Months && canAfford) {
                installment.setPaidAmount(adjustedInstallmentAmount);
                installment.setPaymentDate(paymentDate);
                installment.setPaid(true);
                customer.reduceUsedCreditLimit(installmentAmount);
                receivedPayment = receivedPayment.subtract(adjustedInstallmentAmount);
                paidInstallmentCount++;
                totalSpent = totalSpent.add(adjustedInstallmentAmount);
            } else {
                log.info("loanId = {}, within3Months = {}, canAfford = {}", loanPayRequestDto.loanId(), within3Months, canAfford);
                break;
            }
        }

        loanInstallmentService.saveAll(unPaidLoanInstallmentList);

        boolean allPaid = loanInstallmentService
                .getNotPaidInstallmentsOfLoanEntity(loan.getId()).isEmpty();

        if (allPaid) {
            loan.setPaid(true);
            loanRepository.save(loan);
        }

        return new LoanPaymentResponseDto(loan.getId(), paidInstallmentCount, totalSpent, allPaid);
    }

    private void checkCustomerCreditLimit(Customer customer, BigDecimal loanAmount) {
        BigDecimal remainingCreditLimit = customer.getRemainingCreditLimit();

        if (remainingCreditLimit.compareTo(loanAmount) < 0) {
            log.info("Remaining Credit Limit is less than Loan credit limit. remainingCreditLimit = {} loanAmount = {}", remainingCreditLimit, loanAmount);
            throw new CreditLimitExceededException(customer.getCreditLimit(), customer.getUsedCreditLimit().add(loanAmount));
        }
    }

    private BigDecimal getInstallmentPaymentAmount(LocalDate paymentDate, BigDecimal installmentAmount, LocalDate dueDate) {
        BigDecimal installmentPaymentAmount = installmentAmount;
        long daysDifference = DAYS.between(paymentDate, dueDate);

        if (daysDifference > 0) {
            BigDecimal discount = calculateAmountDifference(installmentAmount, daysDifference, RoundingMode.HALF_DOWN);
            installmentPaymentAmount = installmentAmount.subtract(discount);
        }

        if (daysDifference < 0) {
            BigDecimal penalty = calculateAmountDifference(installmentAmount, Math.abs(daysDifference), RoundingMode.HALF_UP);
            installmentPaymentAmount = installmentAmount.add(penalty);
        }

        return installmentPaymentAmount;
    }

    private BigDecimal calculateAmountDifference(BigDecimal installmentAmount, long daysDifference, RoundingMode roundingMode) {
        return installmentAmount
                .multiply(priceMultiplier)
                .multiply(new BigDecimal(daysDifference))
                .setScale(2, roundingMode);
    }

}
