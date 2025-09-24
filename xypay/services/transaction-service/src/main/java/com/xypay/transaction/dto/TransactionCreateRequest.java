package com.xypay.transaction.dto;

import com.xypay.transaction.domain.TransactionChannel;
import com.xypay.transaction.domain.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Data
public class TransactionCreateRequest {
    
    @NotNull(message = "Account ID is required")
    private UUID accountId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "Amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal amount;
    
    @NotNull(message = "Transaction type is required")
    private TransactionType transactionType;
    
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @Size(max = 100, message = "Reference must not exceed 100 characters")
    private String reference;
    
    @NotNull(message = "Channel is required")
    private TransactionChannel channel;
    
    @Size(max = 100, message = "Device fingerprint must not exceed 100 characters")
    private String deviceFingerprint;
    
    @Size(max = 45, message = "IP address must not exceed 45 characters")
    private String ipAddress;
    
    @Size(max = 100, message = "Location must not exceed 100 characters")
    private String location;
    
    @Size(max = 3, message = "Currency code must be 3 characters")
    private String currencyCode = "USD";
    
    @DecimalMin(value = "0.0", message = "Fee amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Fee amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal feeAmount = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.0", message = "Tax amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Tax amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Size(max = 100, message = "Created by must not exceed 100 characters")
    private String createdBy;
    
    private Map<String, Object> metadata;
}
