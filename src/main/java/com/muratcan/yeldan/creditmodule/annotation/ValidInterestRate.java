package com.muratcan.yeldan.creditmodule.annotation;

import com.muratcan.yeldan.creditmodule.validator.InterestRateValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = InterestRateValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidInterestRate {

    String message() default "Invalid interest rate. Must be between configured min and max.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
