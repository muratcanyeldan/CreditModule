package com.muratcan.yeldan.creditmodule.validator;

import com.muratcan.yeldan.creditmodule.annotation.ValidInstallmentCount;
import com.muratcan.yeldan.creditmodule.constant.AvailableParameters;
import com.muratcan.yeldan.creditmodule.dto.ParameterDto;
import com.muratcan.yeldan.creditmodule.service.ParameterService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class InstallmentCountValidator implements ConstraintValidator<ValidInstallmentCount, Integer> {

    private final ParameterService parameterService;

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        List<Integer> validInstallmentCounts = fetchValidInstallmentsFromParameterTable();

        boolean allowed = validInstallmentCounts.contains(value);
        if (!allowed) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            String.format("Installment count %d must be one of %s",
                                    value,
                                    validInstallmentCounts))
                    .addConstraintViolation();
        }

        return allowed;
    }

    private List<Integer> fetchValidInstallmentsFromParameterTable() {
        try {
            ParameterDto parameterDto = parameterService.findByName(AvailableParameters.VALID_INSTALLMENT_COUNTS.name());
            if (parameterDto != null && parameterDto.value() != null) {
                return Arrays.stream(parameterDto.value().split(","))
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .toList();
            }
        } catch (Exception _) {
            return List.of(6, 9, 12, 24);
        }
        return List.of(6, 9, 12, 24);
    }
}
