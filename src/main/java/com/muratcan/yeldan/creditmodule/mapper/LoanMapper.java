package com.muratcan.yeldan.creditmodule.mapper;

import com.muratcan.yeldan.creditmodule.dto.LoanDto;
import com.muratcan.yeldan.creditmodule.entity.Loan;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LoanMapper {

    public LoanDto toDto(Loan loan) {
        if (loan == null) {
            return null;
        }
        return new LoanDto(
                loan.getId(),
                loan.getCustomerId(),
                loan.getLoanAmount(),
                loan.getNumberOfInstallments(),
                loan.getInterestRate(),
                loan.getCreateDate(),
                loan.isPaid()
        );
    }

    public Loan toEntity(LoanDto dto) {
        if (dto == null) {
            return null;
        }
        return Loan.builder()
                .id(dto.id())
                .customerId(dto.customerId())
                .loanAmount(dto.loanAmount())
                .numberOfInstallments(dto.numberOfInstallments())
                .interestRate(dto.interestRate())
                .createDate(dto.createDate())
                .isPaid(dto.isPaid())
                .build();
    }

    public List<LoanDto> toDtoList(List<Loan> loans) {
        if (loans == null) {
            return List.of();
        }
        return loans.stream().map(this::toDto).toList();
    }

    public List<Loan> toEntityList(List<LoanDto> loanDtos) {
        if (loanDtos == null) {
            return List.of();
        }
        return loanDtos.stream().map(this::toEntity).toList();
    }
}
