package com.muratcan.yeldan.creditmodule.controller;

import com.muratcan.yeldan.creditmodule.dto.LoanDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanCreateRequestDto;
import com.muratcan.yeldan.creditmodule.dto.request.LoanPayRequestDto;
import com.muratcan.yeldan.creditmodule.dto.response.LoanPaymentResponseDto;
import com.muratcan.yeldan.creditmodule.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/loan")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or @authService.canAccessCustomer(#request.customerId())")
    public ResponseEntity<LoanDto> createLoan(@Valid @RequestBody LoanCreateRequestDto request) {
        LoanDto response = loanService.createLoan(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @authService.canAccessCustomer(#customerId)")
    public ResponseEntity<List<LoanDto>> getLoans(@PathVariable(name = "customerId") Long customerId,
                                                  @RequestParam(name = "number_of_installments", required = false) Integer numberOfInstallments,
                                                  @RequestParam(name = "is_paid", required = false) Boolean isPaid) {
        List<LoanDto> response = loanService.listLoansOfCustomer(customerId, numberOfInstallments, isPaid);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pay")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CUSTOMER')")
    public ResponseEntity<LoanPaymentResponseDto> payLoan(@Valid @RequestBody LoanPayRequestDto request) {
        LoanPaymentResponseDto response = loanService.payLoan(request);
        return ResponseEntity.ok(response);
    }

}
