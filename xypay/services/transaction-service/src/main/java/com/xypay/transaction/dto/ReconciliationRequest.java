package com.xypay.transaction.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
public class ReconciliationRequest {
    
    @NotNull(message = "Transaction ID is required")
    private UUID transactionId;
    
    @NotBlank(message = "Reconciliation reference is required")
    @Size(max = 100, message = "Reconciliation reference must not exceed 100 characters")
    private String reconciliationReference;
    
    @Size(max = 100, message = "External reference must not exceed 100 characters")
    private String externalReference;
    
    @Size(max = 50, message = "External system must not exceed 50 characters")
    private String externalSystem;
    
    @DecimalMin(value = "0.0", message = "Amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal amount;
    
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    private String currencyCode;
    
    private LocalDateTime reconciliationDate;
    
    private LocalDateTime valueDate;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @DecimalMin(value = "0.0", message = "Variance amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Variance amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal varianceAmount;
    
    @Size(max = 200, message = "Variance reason must not exceed 200 characters")
    private String varianceReason;
    
    @Size(max = 20, message = "GL account code must not exceed 20 characters")
    private String glAccountCode;
    
    @Size(max = 100, message = "Reconciled by must not exceed 100 characters")
    private String reconciledBy;
    
    @Size(max = 100, message = "Approved by must not exceed 100 characters")
    private String approvedBy;
    
    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;
    
    private Map<String, Object> metadata;
}
