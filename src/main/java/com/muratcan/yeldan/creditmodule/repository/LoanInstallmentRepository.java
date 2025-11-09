package com.muratcan.yeldan.creditmodule.repository;

import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanInstallmentRepository extends JpaRepository<LoanInstallment, Long> {
    List<LoanInstallment> findAllByLoanId(Long loanId);

    List<LoanInstallment> findAllByLoanIdAndIsPaidFalseOrderByDueDate(Long loanId);
}
