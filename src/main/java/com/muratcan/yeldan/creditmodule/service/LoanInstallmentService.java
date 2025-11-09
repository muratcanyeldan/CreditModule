package com.muratcan.yeldan.creditmodule.service;

import com.muratcan.yeldan.creditmodule.dto.LoanInstallmentDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;

import java.util.List;

public interface LoanInstallmentService {

    void createLoanInstallments(LoanCreateRequestDto loanCreateRequestDto, Long loanId);

    List<LoanInstallmentDto> getInstallmentsOfLoan(Long loanId);

    List<LoanInstallment> getInstallmentsOfLoanEntity(Long loanId);

    List<LoanInstallment> getNotPaidInstallmentsOfLoanEntity(Long loanId);

    void saveAll(List<LoanInstallment> loanInstallments);

}
