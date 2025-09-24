package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "product_code", unique = true, nullable = false)
    private String productCode;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "product_description")
    private String productDescription;

    @Column(name = "loan_type", nullable = false)
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO, EDUCATION, etc.

    @Column(name = "interest_type", nullable = false)
    private String interestType; // FIXED, VARIABLE, FLOATING

    @Column(name = "interest_calculation_method", nullable = false)
    private String interestCalculationMethod; // SIMPLE, COMPOUND, REDUCING_BALANCE, 
                                             // FLAT_RATE, EFFECTIVE_RATE

    @Column(name = "compounding_frequency", nullable = false)
    private String compoundingFrequency; // DAILY, MONTHLY, QUARTERLY, ANNUALLY

    @Column(name = "min_interest_rate", nullable = false)
    private BigDecimal minInterestRate;

    @Column(name = "max_interest_rate", nullable = false)
    private BigDecimal maxInterestRate;

    @Column(name = "default_interest_rate", nullable = false)
    private BigDecimal defaultInterestRate;

    @Column(name = "min_loan_amount", nullable = false)
    private BigDecimal minLoanAmount;

    @Column(name = "max_loan_amount", nullable = false)
    private BigDecimal maxLoanAmount;

    @Column(name = "min_tenure_months", nullable = false)
    private Integer minTenureMonths;

    @Column(name = "max_tenure_months", nullable = false)
    private Integer maxTenureMonths;

    @Column(name = "repayment_frequency", nullable = false)
    private String repaymentFrequency; // MONTHLY, QUARTERLY, SEMI_ANNUALLY, ANNUALLY

    @Column(name = "grace_period_days")
    private Integer gracePeriodDays = 0;

    @Column(name = "late_payment_fee")
    private BigDecimal latePaymentFee = BigDecimal.ZERO;

    @Column(name = "late_payment_fee_type")
    private String latePaymentFeeType = "FIXED"; // FIXED, PERCENTAGE

    @Column(name = "early_payment_penalty")
    private BigDecimal earlyPaymentPenalty = BigDecimal.ZERO;

    @Column(name = "early_payment_penalty_type")
    private String earlyPaymentPenaltyType = "PERCENTAGE"; // FIXED, PERCENTAGE

    @Column(name = "processing_fee")
    private BigDecimal processingFee = BigDecimal.ZERO;

    @Column(name = "processing_fee_type")
    private String processingFeeType = "PERCENTAGE"; // FIXED, PERCENTAGE

    @Column(name = "requires_collateral", nullable = false)
    private Boolean requiresCollateral = false;

    @Column(name = "collateral_types")
    private String collateralTypes; // JSON array of accepted collateral types

    @Column(name = "min_credit_score")
    private Integer minCreditScore = 300;

    @Column(name = "max_credit_score")
    private Integer maxCreditScore = 850;

    @Column(name = "min_monthly_income")
    private BigDecimal minMonthlyIncome = BigDecimal.ZERO;

    @Column(name = "max_debt_to_income_ratio")
    private BigDecimal maxDebtToIncomeRatio = new BigDecimal("0.5");

    @Column(name = "islamic_structure")
    private String islamicStructure; // MURABAHA, IJARA, MUSHARAKA, MUDARABA, etc.

    @Column(name = "risk_category", nullable = false)
    private String riskCategory; // LOW, MEDIUM, HIGH

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_digital_only", nullable = false)
    private Boolean isDigitalOnly = false;

    @Column(name = "requires_guarantor", nullable = false)
    private Boolean requiresGuarantor = false;

    @Column(name = "max_guarantors")
    private Integer maxGuarantors = 0;

    @Column(name = "approval_workflow")
    private String approvalWorkflow; // JSON configuration for approval stages

    @Column(name = "required_documents")
    private String requiredDocuments; // JSON array of required document types

    @Column(name = "terms_and_conditions")
    private String termsAndConditions;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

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
