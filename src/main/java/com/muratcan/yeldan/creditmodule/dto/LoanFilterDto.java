package com.muratcan.yeldan.creditmodule.dto;

public record LoanFilterDto(Long customerId, Integer numberOfInstallments, Boolean isPaid) {
}
