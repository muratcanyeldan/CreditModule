package com.muratcan.yeldan.creditmodule.controller;

import com.muratcan.yeldan.creditmodule.dto.LoanInstallmentDto;
import com.muratcan.yeldan.creditmodule.service.LoanInstallmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/loan-installments")
@RequiredArgsConstructor
public class LoanInstallmentController {

    private final LoanInstallmentService loanInstallmentService;

    @GetMapping("/{loanId}")
    public ResponseEntity<List<LoanInstallmentDto>> getInstallmentsOfLoan(@PathVariable(name = "loanId") Long loanId) {
        List<LoanInstallmentDto> response = loanInstallmentService.getInstallmentsOfLoan(loanId);
        return ResponseEntity.ok(response);
    }
}
