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
public class LoanApplicationRequest {

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotBlank(message = "Loan type is required")
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO

    @NotNull(message = "Requested amount is required")
    @DecimalMin(value = "1000.00", message = "Minimum loan amount is 1,000")
    @DecimalMax(value = "10000000.00", message = "Maximum loan amount is 10,000,000")
    private BigDecimal requestedAmount;

    @NotNull(message = "Loan tenure is required")
    @Min(value = 1, message = "Minimum loan tenure is 1 month")
    @Max(value = 60, message = "Maximum loan tenure is 60 months")
    private Integer loanTenureMonths;

    @NotBlank(message = "Purpose is required")
    private String purpose;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.01", message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    @NotBlank(message = "Employment status is required")
    private String employmentStatus; // EMPLOYED, SELF_EMPLOYED, UNEMPLOYED, RETIRED

    private String employerName;

    private Integer employmentDurationMonths;

    private BigDecimal existingLoans = BigDecimal.ZERO;

    private BigDecimal existingMonthlyPayments = BigDecimal.ZERO;

    private String description;
}
