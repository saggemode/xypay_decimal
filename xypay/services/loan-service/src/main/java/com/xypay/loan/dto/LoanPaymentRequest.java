package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanPaymentRequest {

    @NotNull(message = "Loan ID is required")
    private UUID loanId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Payment amount must be greater than 0")
    private BigDecimal paymentAmount;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod; // BANK_TRANSFER, CARD, CASH, MOBILE_MONEY

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private String description;

    private String externalReference;

    private String channel = "WEB"; // WEB, MOBILE, POS, ATM
}
