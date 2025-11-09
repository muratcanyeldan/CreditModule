package com.muratcan.yeldan.creditmodule.dto.response;


import com.muratcan.yeldan.creditmodule.constant.Role;

import java.math.BigDecimal;

public record CustomerResponseDto(
        Long id,
        String name,
        String surname,
        BigDecimal creditLimit,
        BigDecimal usedCreditLimit,
        String username,
        Role role
) {
}
