package com.muratcan.yeldan.creditmodule.validator;

import com.muratcan.yeldan.creditmodule.annotation.ValidInterestRate;
import com.muratcan.yeldan.creditmodule.constant.AvailableParameters;
import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.service.ParameterService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class InterestRateValidator implements ConstraintValidator<ValidInterestRate, BigDecimal> {

    private final ParameterService parameterService;

    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        BigDecimal minRate;
        BigDecimal maxRate;
        try {
            ParameterDto minParam = parameterService.findByName(AvailableParameters.INTEREST_RATE_MIN.name());
            ParameterDto maxParam = parameterService.findByName(AvailableParameters.INTEREST_RATE_MAX.name());

            minRate = new BigDecimal(minParam.value());
            maxRate = new BigDecimal(maxParam.value());
        } catch (Exception _) {
            minRate = BigDecimal.valueOf(0.1);
            maxRate = BigDecimal.valueOf(0.5);
        }

        boolean withinRange = value.compareTo(minRate) >= 0 && value.compareTo(maxRate) <= 0;
        if (!withinRange) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            String.format("Interest rate %s must be between %s and %s",
                                    value.stripTrailingZeros().toPlainString(),
                                    minRate.stripTrailingZeros().toPlainString(),
                                    maxRate.stripTrailingZeros().toPlainString()))
                    .addConstraintViolation();
        }

        return withinRange;
    }
}
