package com.muratcan.yeldan.creditmodule.dto;

import java.math.BigDecimal;

public record CustomerDto(
        Long id,
        String name,
        String surname,
        BigDecimal creditLimit,
        BigDecimal usedCreditLimit
) {
}