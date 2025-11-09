package com.muratcan.yeldan.creditmodule.entity;

import com.muratcan.yeldan.creditmodule.constant.Role;
import com.muratcan.yeldan.creditmodule.exception.CreditLimitExceededException;
import com.muratcan.yeldan.creditmodule.exception.InvalidCreditOperationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    @Test
    void addToUsedCreditLimit_whenAmountValid_increasesUsage() {
        Customer customer = createCustomer(new BigDecimal("1000"), BigDecimal.ZERO);

        customer.addToUsedCreditLimit(new BigDecimal("200"));

        assertThat(customer.getUsedCreditLimit()).isEqualByComparingTo("200");
        assertThat(customer.getRemainingCreditLimit()).isEqualByComparingTo("800");
    }

    @Test
    void addToUsedCreditLimit_whenAmountNonPositive_throwsInvalidCreditOperationException() {
        Customer customer = createCustomer(new BigDecimal("1000"), BigDecimal.ZERO);

        assertThatThrownBy(() -> customer.addToUsedCreditLimit(BigDecimal.ZERO))
                .isInstanceOf(InvalidCreditOperationException.class);
        assertThatThrownBy(() -> customer.addToUsedCreditLimit(new BigDecimal("-5")))
                .isInstanceOf(InvalidCreditOperationException.class);
    }

    @Test
    void addToUsedCreditLimit_whenExceedingLimit_throwsCreditLimitExceededException() {
        Customer customer = createCustomer(new BigDecimal("1000"), new BigDecimal("900"));

        assertThatThrownBy(() -> customer.addToUsedCreditLimit(new BigDecimal("200")))
                .isInstanceOf(CreditLimitExceededException.class);
    }

    @Test
    void reduceUsedCreditLimit_whenAmountValid_reducesUsage() {
        Customer customer = createCustomer(new BigDecimal("1000"), new BigDecimal("500"));

        customer.reduceUsedCreditLimit(new BigDecimal("200"));

        assertThat(customer.getUsedCreditLimit()).isEqualByComparingTo("300");
    }

    @Test
    void reduceUsedCreditLimit_whenAmountNonPositive_throwsInvalidCreditOperationException() {
        Customer customer = createCustomer(new BigDecimal("1000"), new BigDecimal("500"));

        assertThatThrownBy(() -> customer.reduceUsedCreditLimit(BigDecimal.ZERO))
                .isInstanceOf(InvalidCreditOperationException.class);
        assertThatThrownBy(() -> customer.reduceUsedCreditLimit(new BigDecimal("-10")))
                .isInstanceOf(InvalidCreditOperationException.class);
    }

    @Test
    void reduceUsedCreditLimit_whenResultWouldBeNegative_throwsInvalidCreditOperationException() {
        Customer customer = createCustomer(new BigDecimal("1000"), new BigDecimal("100"));

        assertThatThrownBy(() -> customer.reduceUsedCreditLimit(new BigDecimal("200")))
                .isInstanceOf(InvalidCreditOperationException.class);
    }

    private Customer createCustomer(BigDecimal limit, BigDecimal used) {
        return Customer.builder()
                .id(1L)
                .name("Test")
                .surname("User")
                .creditLimit(limit)
                .usedCreditLimit(used)
                .username("customer-test")
                .password("password")
                .role(Role.CUSTOMER)
                .build();
    }
}
