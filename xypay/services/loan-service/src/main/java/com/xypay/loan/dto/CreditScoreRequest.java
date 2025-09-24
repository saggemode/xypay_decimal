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
public class CreditScoreRequest {

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0.01", message = "Monthly income must be greater than 0")
    private BigDecimal monthlyIncome;

    @NotNull(message = "Existing loans amount is required")
    @DecimalMin(value = "0.00", message = "Existing loans cannot be negative")
    private BigDecimal existingLoans;

    @NotNull(message = "Existing monthly payments is required")
    @DecimalMin(value = "0.00", message = "Existing monthly payments cannot be negative")
    private BigDecimal existingMonthlyPayments;

    @NotBlank(message = "Employment status is required")
    private String employmentStatus; // EMPLOYED, SELF_EMPLOYED, UNEMPLOYED, RETIRED

    private Integer employmentDurationMonths = 0;

    private String employerName;

    private BigDecimal requestedLoanAmount;

    private Integer requestedLoanTenureMonths;

    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO

    private String purpose;
}
