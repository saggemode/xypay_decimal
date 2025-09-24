package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanProductRequest {

    @NotBlank(message = "Product code is required")
    private String productCode;

    @NotBlank(message = "Product name is required")
    private String productName;

    private String productDescription;

    @NotBlank(message = "Loan type is required")
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO, EDUCATION

    @NotBlank(message = "Interest type is required")
    private String interestType; // FIXED, VARIABLE, FLOATING

    @NotBlank(message = "Interest calculation method is required")
    private String interestCalculationMethod; // SIMPLE, COMPOUND, REDUCING_BALANCE, FLAT_RATE, EFFECTIVE_RATE

    @NotBlank(message = "Compounding frequency is required")
    private String compoundingFrequency; // DAILY, MONTHLY, QUARTERLY, ANNUALLY

    @NotNull(message = "Minimum interest rate is required")
    @DecimalMin(value = "0.00", message = "Minimum interest rate must be >= 0")
    private BigDecimal minInterestRate;

    @NotNull(message = "Maximum interest rate is required")
    @DecimalMin(value = "0.00", message = "Maximum interest rate must be >= 0")
    private BigDecimal maxInterestRate;

    @NotNull(message = "Default interest rate is required")
    @DecimalMin(value = "0.00", message = "Default interest rate must be >= 0")
    private BigDecimal defaultInterestRate;

    @NotNull(message = "Minimum loan amount is required")
    @DecimalMin(value = "0.01", message = "Minimum loan amount must be > 0")
    private BigDecimal minLoanAmount;

    @NotNull(message = "Maximum loan amount is required")
    @DecimalMin(value = "0.01", message = "Maximum loan amount must be > 0")
    private BigDecimal maxLoanAmount;

    @NotNull(message = "Minimum tenure is required")
    @Min(value = 1, message = "Minimum tenure must be >= 1")
    private Integer minTenureMonths;

    @NotNull(message = "Maximum tenure is required")
    @Min(value = 1, message = "Maximum tenure must be >= 1")
    private Integer maxTenureMonths;

    @NotBlank(message = "Repayment frequency is required")
    private String repaymentFrequency; // MONTHLY, QUARTERLY, SEMI_ANNUALLY, ANNUALLY

    private Integer gracePeriodDays = 0;

    private BigDecimal latePaymentFee = BigDecimal.ZERO;

    private String latePaymentFeeType = "FIXED"; // FIXED, PERCENTAGE

    private BigDecimal earlyPaymentPenalty = BigDecimal.ZERO;

    private String earlyPaymentPenaltyType = "PERCENTAGE"; // FIXED, PERCENTAGE

    private BigDecimal processingFee = BigDecimal.ZERO;

    private String processingFeeType = "PERCENTAGE"; // FIXED, PERCENTAGE

    @NotNull(message = "Requires collateral flag is required")
    private Boolean requiresCollateral = false;

    private String collateralTypes; // JSON array of accepted collateral types

    private Integer minCreditScore = 300;

    private Integer maxCreditScore = 850;

    private BigDecimal minMonthlyIncome = BigDecimal.ZERO;

    private BigDecimal maxDebtToIncomeRatio = new BigDecimal("0.5");

    private String islamicStructure; // MURABAHA, IJARA, MUSHARAKA, MUDARABA

    @NotBlank(message = "Risk category is required")
    private String riskCategory; // LOW, MEDIUM, HIGH

    @NotNull(message = "Active flag is required")
    private Boolean isActive = true;

    @NotNull(message = "Digital only flag is required")
    private Boolean isDigitalOnly = false;

    @NotNull(message = "Requires guarantor flag is required")
    private Boolean requiresGuarantor = false;

    private Integer maxGuarantors = 0;

    private String approvalWorkflow; // JSON configuration for approval stages

    private String requiredDocuments; // JSON array of required document types

    private String termsAndConditions;

    private String createdBy;

    private String updatedBy;
}
