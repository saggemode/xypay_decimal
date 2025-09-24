package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "deposits")
public class Deposit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "deposit_reference", nullable = false, unique = true)
    private String depositReference;
    
    @Column(name = "deposit_type", nullable = false)
    private String depositType; // SAVINGS, CHECKING, TIME_DEPOSIT, CERTIFICATE_OF_DEPOSIT
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "principal_amount", nullable = false)
    private BigDecimal principalAmount;
    
    @Column(name = "current_balance")
    private BigDecimal currentBalance;
    
    @Column(name = "interest_rate", nullable = false)
    private BigDecimal interestRate;
    
    @Column(name = "maturity_date")
    private LocalDate maturityDate;
    
    @Column(name = "opening_date", nullable = false)
    private LocalDate openingDate;
    
    @Column(name = "bank_name", nullable = false)
    private String bankName;
    
    @Column(name = "bank_code")
    private String bankCode;
    
    @Column(name = "account_number")
    private String accountNumber;
    
    @Column(name = "routing_number")
    private String routingNumber;
    
    @Column(name = "swift_code")
    private String swiftCode;
    
    @Column(name = "interest_calculation_method")
    private String interestCalculationMethod; // SIMPLE, COMPOUND
    
    @Column(name = "compounding_frequency")
    private String compoundingFrequency; // DAILY, MONTHLY, QUARTERLY, ANNUALLY
    
    @Column(name = "minimum_balance")
    private BigDecimal minimumBalance;
    
    @Column(name = "penalty_rate")
    private BigDecimal penaltyRate;
    
    @Column(name = "status", nullable = false)
    private String status = "ACTIVE"; // ACTIVE, MATURED, CLOSED, FROZEN
    
    @Column(name = "risk_rating")
    private String riskRating; // AAA, AA, A, BBB, BB, B, CCC, CC, C, D
    
    @Column(name = "insured_amount")
    private BigDecimal insuredAmount;
    
    @Column(name = "insurance_provider")
    private String insuranceProvider;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approval_date")
    private LocalDateTime approvalDate;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
