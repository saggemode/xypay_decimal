package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentRequest {

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum loan amount is 1,000")
    private BigDecimal loanAmount;

    @NotBlank(message = "Loan type is required")
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.01", message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    private BigDecimal existingMonthlyPayments = BigDecimal.ZERO;

    private BigDecimal collateralValue;

    private String industry;

    private Integer employmentDurationMonths;

    private String employmentStatus; // EMPLOYED, SELF_EMPLOYED, UNEMPLOYED, RETIRED

    private String employerName;

    private String businessType; // For business loans

    private Integer businessYears;

    private BigDecimal annualRevenue; // For business loans

    private String collateralType;

    private String collateralDescription;

    private String guarantorName;

    private String guarantorPhone;

    private BigDecimal guarantorIncome;

    private String guarantorEmploymentStatus;

    private String purpose;

    private String description;
}
