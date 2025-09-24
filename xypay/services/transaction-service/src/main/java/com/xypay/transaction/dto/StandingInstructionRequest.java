package com.xypay.transaction.dto;

import com.xypay.transaction.domain.TransactionChannel;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.domain.StandingInstructionFrequency;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
public class StandingInstructionRequest {
    
    @NotNull(message = "Account ID is required")
    private UUID accountId;
    
    private UUID counterpartAccountId;
    
    @NotBlank(message = "Beneficiary name is required")
    @Size(max = 200, message = "Beneficiary name must not exceed 200 characters")
    private String beneficiaryName;
    
    @Size(max = 50, message = "Beneficiary account number must not exceed 50 characters")
    private String beneficiaryAccountNumber;
    
    @Size(max = 20, message = "Beneficiary bank code must not exceed 20 characters")
    private String beneficiaryBankCode;
    
    @Size(max = 200, message = "Beneficiary bank name must not exceed 200 characters")
    private String beneficiaryBankName;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "Amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal amount;
    
    @NotNull(message = "Transaction type is required")
    private TransactionType transactionType;
    
    @NotNull(message = "Frequency is required")
    private StandingInstructionFrequency frequency;
    
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @Size(max = 100, message = "Reference must not exceed 100 characters")
    private String reference;
    
    @NotNull(message = "Start date is required")
    @Future(message = "Start date must be in the future")
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
    
    private Integer maxExecutions;
    
    @NotBlank(message = "Currency code is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    private String currencyCode = "USD";
    
    @DecimalMin(value = "0.0", message = "Fee amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Fee amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal feeAmount = BigDecimal.ZERO;
    
    @NotNull(message = "Channel is required")
    private TransactionChannel channel;
    
    @Size(max = 100, message = "Created by must not exceed 100 characters")
    private String createdBy;
    
    private Map<String, Object> metadata;
}

