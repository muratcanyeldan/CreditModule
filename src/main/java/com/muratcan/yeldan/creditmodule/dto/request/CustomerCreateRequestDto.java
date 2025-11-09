package com.muratcan.yeldan.creditmodule.dto.request;

import com.muratcan.yeldan.creditmodule.constant.Role;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CustomerCreateRequestDto(
        @NotNull(message = "Name is required")
        String name,

        @NotNull(message = "Surname is required")
        String surname,

        @NotNull(message = "CreditLimit is required")
        @Min(value = 1, message = "Credit limit must be a positive number")
        BigDecimal creditLimit,

        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password,

        @NotNull(message = "Role is required")
        Role role
) {
}
