package com.muratcan.yeldan.creditmodule.mapper;

import com.muratcan.yeldan.creditmodule.dto.LoanInstallmentDto;
import com.muratcan.yeldan.creditmodule.entity.LoanInstallment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LoanInstallmentMapper {

    public LoanInstallmentDto toDto(LoanInstallment installment) {
        if (installment == null) {
            return null;
        }
        return new LoanInstallmentDto(
                installment.getId(),
                installment.getLoanId(),
                installment.getAmount(),
                installment.getPaidAmount(),
                installment.getDueDate(),
                installment.getPaymentDate(),
                installment.isPaid()
        );
    }

    public LoanInstallment toEntity(LoanInstallmentDto dto) {
        if (dto == null) {
            return null;
        }
        return LoanInstallment.builder()
                .id(dto.id())
                .loanId(dto.loanId())
                .amount(dto.amount())
                .paidAmount(dto.paidAmount())
                .dueDate(dto.dueDate())
                .paymentDate(dto.paymentDate())
                .isPaid(dto.isPaid())
                .build();
    }

    public List<LoanInstallmentDto> toDtoList(List<LoanInstallment> installments) {
        if (installments == null) {
            return List.of();
        }
        return installments.stream().map(this::toDto).toList();
    }

    public List<LoanInstallment> toEntityList(List<LoanInstallmentDto> dtos) {
        if (dtos == null) {
            return List.of();
        }
        return dtos.stream().map(this::toEntity).toList();
    }
}
