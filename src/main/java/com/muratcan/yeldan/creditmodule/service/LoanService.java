package com.muratcan.yeldan.creditmodule.service;

import com.muratcan.yeldan.creditmodule.dto.LoanDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanPayRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.LoanPaymentResponseDto;

import java.util.List;

public interface LoanService {

    LoanDto createLoan(LoanCreateRequestDto loanCreateRequestDto);

    List<LoanDto> listLoansOfCustomer(Long customerId, Integer numberOfInstallments, Boolean isPaid);

    LoanPaymentResponseDto payLoan(LoanPayRequestDto loanPayRequestDto);
}
