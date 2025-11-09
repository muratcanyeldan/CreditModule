package com.muratcan.yeldan.creditmodule.entity;

import com.muratcan.yeldan.creditmodule.constant.Role;
import com.muratcan.yeldan.creditmodule.exception.CreditLimitExceededException;
import com.muratcan.yeldan.creditmodule.exception.InvalidCreditOperationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer name cannot be null")
    @Column(name = "name")
    private String name;

    @NotNull(message = "Customer surname cannot be null")
    @Column(name = "surname")
    private String surname;

    @NotNull(message = "Credit limit cannot be null")
    @Column(name = "credit_limit")
    private BigDecimal creditLimit;

    @Builder.Default
    @Column(name = "used_credit_limit")
    private BigDecimal usedCreditLimit = BigDecimal.ZERO;

    @NotNull(message = "Username cannot be null")
    @Column(unique = true)
    private String username;

    @NotNull(message = "Password cannot be null")
    @Column(name = "password")
    private String password;

    @NotNull(message = "Customer role cannot be null")
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;

    @Transient
    public BigDecimal getRemainingCreditLimit() {
        return creditLimit.subtract(usedCreditLimit);
    }

    public void addToUsedCreditLimit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCreditOperationException("Amount must be positive");
        }

        BigDecimal newUsed = this.usedCreditLimit.add(amount);
        if (newUsed.compareTo(this.creditLimit) > 0) {
            throw new CreditLimitExceededException(this.creditLimit, newUsed);
        }
        this.usedCreditLimit = newUsed;
    }

    public void reduceUsedCreditLimit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidCreditOperationException("Amount must be positive");
        }

        BigDecimal newUsed = this.usedCreditLimit.subtract(amount);
        if (newUsed.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidCreditOperationException("Used credit cannot go below zero");
        }
        this.usedCreditLimit = newUsed;
    }
}
