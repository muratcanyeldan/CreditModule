package com.muratcan.yeldan.creditmodule.validator;

import com.muratcan.yeldan.creditmodule.annotation.ValidInterestRate;
import com.muratcan.yeldan.creditmodule.constant.AvailableParameters;
import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.service.ParameterService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorFactory;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class InterestRateValidatorTest {

    private ParameterService parameterService;

    @BeforeEach
    void setUp() {
        parameterService = mock(ParameterService.class);
    }

    @Test
    void validate_whenValueWithinConfiguredRange_hasNoViolations() {
        stubRange("0.1", "0.5");
        Validator validator = validator(parameterService);

        Set<ConstraintViolation<TestRequest>> violations =
                validator.validate(new TestRequest(new BigDecimal("0.2")));

        assertThat(violations).isEmpty();
    }

    @Test
    void validate_whenValueBelowMinimum_reportsDynamicMessage() {
        stubRange("0.1", "0.5");
        Validator validator = validator(parameterService);

        Set<ConstraintViolation<TestRequest>> violations =
                validator.validate(new TestRequest(new BigDecimal("0.05")));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .contains("Interest rate 0.05 must be between 0.1 and 0.5");
    }

    @Test
    void validate_whenParameterLookupFails_usesFallbackDefaults() {
        when(parameterService.findByName(eq(AvailableParameters.INTEREST_RATE_MIN.name())))
                .thenThrow(new RuntimeException("boom"));
        when(parameterService.findByName(eq(AvailableParameters.INTEREST_RATE_MAX.name())))
                .thenThrow(new RuntimeException("boom"));
        Validator validator = validator(parameterService);

        Set<ConstraintViolation<TestRequest>> violations =
                validator.validate(new TestRequest(new BigDecimal("0.8")));

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .contains("between 0.1 and 0.5");
    }

    private void stubRange(String min, String max) {
        when(parameterService.findByName(eq(AvailableParameters.INTEREST_RATE_MIN.name())))
                .thenReturn(new ParameterDto(1L, AvailableParameters.INTEREST_RATE_MIN.name(), min));
        when(parameterService.findByName(eq(AvailableParameters.INTEREST_RATE_MAX.name())))
                .thenReturn(new ParameterDto(2L, AvailableParameters.INTEREST_RATE_MAX.name(), max));
    }

    private Validator validator(ParameterService parameterService) {
        ValidatorFactory factory = Validation.byDefaultProvider()
                .configure()
                .constraintValidatorFactory(new ParameterAwareConstraintValidatorFactory(parameterService))
                .buildValidatorFactory();
        return factory.getValidator();
    }

    private record TestRequest(@ValidInterestRate BigDecimal interestRate) {
    }

    private record ParameterAwareConstraintValidatorFactory(
            ParameterService parameterService) implements ConstraintValidatorFactory {

        @Override
        public <T extends ConstraintValidator<?, ?>> T getInstance(Class<T> key) {
            if (key.equals(InterestRateValidator.class)) {
                return key.cast(new InterestRateValidator(parameterService));
            }
            try {
                return key.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("Failed to instantiate validator %s".formatted(key.getName()), e);
            }
        }

        @Override
        public void releaseInstance(ConstraintValidator<?, ?> constraintValidator) {
            // no operation
        }
    }
}
