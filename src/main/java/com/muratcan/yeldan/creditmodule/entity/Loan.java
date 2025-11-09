package com.muratcan.yeldan.creditmodule.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "loan")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer id cannot be null")
    @Column(name = "customer_id")
    private Long customerId;

    @NotNull(message = "Loan amount cannot be null")
    @Column(name = "loan_amount")
    private BigDecimal loanAmount;

    @NotNull(message = "Number of installments cannot be null")
    @Column(name = "number_of_installments")
    private int numberOfInstallments;

    @NotNull(message = "Interest rate cannot be null")
    @Column(name = "interest_rate")
    private BigDecimal interestRate;

    @Column(name = "create_date")
    private LocalDateTime createDate;

    @Builder.Default
    @Column(name = "is_paid")
    private boolean isPaid = false;

    @PrePersist
    protected void onCreate() {
        this.createDate = LocalDateTime.now();
    }
}
