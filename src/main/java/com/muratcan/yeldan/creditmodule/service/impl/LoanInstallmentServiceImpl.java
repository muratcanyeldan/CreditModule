package com.muratcan.yeldan.creditmodule.service.impl;

import com.muratcan.yeldan.creditmodule.dto.LoanInstallmentDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import com.muratcan.yeldan.creditmodule.exception.LoanInstallmentNotFoundException;
import com.muratcan.yeldan.creditmodule.exception.LoanNotFoundException;
import com.muratcan.yeldan.creditmodule.mapper.LoanInstallmentMapper;
import com.muratcan.yeldan.creditmodule.repository.LoanInstallmentRepository;
import com.muratcan.yeldan.creditmodule.repository.LoanRepository;
import com.muratcan.yeldan.creditmodule.service.AuthService;
import com.muratcan.yeldan.creditmodule.service.LoanInstallmentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanInstallmentServiceImpl implements LoanInstallmentService {

    private final LoanInstallmentRepository loanInstallmentRepository;
    private final LoanRepository loanRepository;
    private final LoanInstallmentMapper mapper;
    private final AuthService authService;

    @Override
    @Transactional
    public void createLoanInstallments(LoanCreateRequestDto loanCreateRequestDto, Long loanId) {

        BigDecimal totalAmount = loanCreateRequestDto.amount().multiply(loanCreateRequestDto.interestRate().add(BigDecimal.ONE));
        BigDecimal installmentAmount = totalAmount.divide(BigDecimal.valueOf(loanCreateRequestDto.numberOfInstallments()), RoundingMode.HALF_UP);

        log.debug("Total amount is {}, installment amount is {}", totalAmount, installmentAmount);

        List<LoanInstallment> loanInstallments = createLoanInstallmentList(loanCreateRequestDto, loanId, installmentAmount);
        loanInstallmentRepository.saveAll(loanInstallments);
    }

    @Override
    public List<LoanInstallmentDto> getInstallmentsOfLoan(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));
        if (!authService.canAccessCustomer(loan.getCustomerId())) {
            log.info("Customer with id {} is not authorized", loan.getCustomerId());
            throw new AccessDeniedException("Customer does not have access to this loan");
        }

        List<LoanInstallment> loanInstallments = getInstallmentsOfLoanEntity(loanId);

        if (loanInstallments.isEmpty()) {
            log.info("No installments found for loan with id {}", loanId);
            throw new LoanInstallmentNotFoundException(loanId);
        }

        return mapper.toDtoList(loanInstallments);
    }

    @Override
    public List<LoanInstallment> getInstallmentsOfLoanEntity(Long loanId) {
        return loanInstallmentRepository.findAllByLoanId(loanId);
    }

    @Override
    public List<LoanInstallment> getNotPaidInstallmentsOfLoanEntity(Long loanId) {
        return loanInstallmentRepository.findAllByLoanIdAndIsPaidFalseOrderByDueDate(loanId);
    }

    @Override
    @Transactional
    public void saveAll(List<LoanInstallment> loanInstallments) {
        loanInstallmentRepository.saveAll(loanInstallments);
    }

    private List<LoanInstallment> createLoanInstallmentList(LoanCreateRequestDto loanCreateRequestDto, Long loanId, BigDecimal installmentAmount) {
        LocalDate now = LocalDate.now();
        List<LoanInstallment> loanList = new ArrayList<>();

        for (int i = 1; i <= loanCreateRequestDto.numberOfInstallments(); i++) {

            LocalDate dueDate = now.plusMonths(i).withDayOfMonth(1);

            LoanInstallment loanInstallment = LoanInstallment.builder()
                    .loanId(loanId)
                    .amount(installmentAmount)
                    .paidAmount(BigDecimal.ZERO)
                    .dueDate(dueDate)
                    .paymentDate(null)
                    .isPaid(false)
                    .build();

            loanList.add(loanInstallment);
        }
        return loanList;
    }

}
