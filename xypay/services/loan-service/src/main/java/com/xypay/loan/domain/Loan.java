package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loan_reference", unique = true, nullable = false)
    private String loanReference;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "loan_type", nullable = false)
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO

    @Column(name = "loan_amount", nullable = false)
    private BigDecimal loanAmount;

    @Column(name = "approved_amount")
    private BigDecimal approvedAmount;

    @Column(name = "interest_rate", nullable = false)
    private BigDecimal interestRate;

    @Column(name = "loan_tenure_months", nullable = false)
    private Integer loanTenureMonths;

    @Column(name = "monthly_payment")
    private BigDecimal monthlyPayment;

    @Column(name = "total_interest")
    private BigDecimal totalInterest;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    @Column(name = "outstanding_principal")
    private BigDecimal outstandingPrincipal;

    @Column(name = "outstanding_interest")
    private BigDecimal outstandingInterest;

    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, APPROVED, DISBURSED, ACTIVE, COMPLETED, DEFAULTED, CANCELLED

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "disbursement_date")
    private LocalDate disbursementDate;

    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    @Column(name = "next_payment_date")
    private LocalDate nextPaymentDate;

    @Column(name = "last_payment_date")
    private LocalDate lastPaymentDate;

    @Column(name = "credit_score")
    private Integer creditScore;

    @Column(name = "risk_rating")
    private String riskRating; // LOW, MEDIUM, HIGH

    @Column(name = "collateral_value")
    private BigDecimal collateralValue;

    @Column(name = "collateral_type")
    private String collateralType;

    @Column(name = "guarantor_name")
    private String guarantorName;

    @Column(name = "guarantor_phone")
    private String guarantorPhone;

    @Column(name = "purpose")
    private String purpose;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (applicationDate == null) {
            applicationDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
