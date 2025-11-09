package com.muratcan.yeldan.creditmodule.dto.request;

import jakarta.validation.constraints.NotNull;

public record ParameterUpdateRequestDto(
        @NotNull(message = "Parameter name cannot be null")
        String name,

        @NotNull(message = "Parameter value cannot be null")
        String value) {
}
