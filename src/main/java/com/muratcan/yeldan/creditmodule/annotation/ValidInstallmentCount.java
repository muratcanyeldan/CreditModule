package com.muratcan.yeldan.creditmodule.annotation;

import com.muratcan.yeldan.creditmodule.validator.InstallmentCountValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = InstallmentCountValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidInstallmentCount {

    String message() default "Invalid number of installments.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
