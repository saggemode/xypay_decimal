package com.xypay.transaction.dto;

import com.xypay.transaction.domain.TransactionChannel;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
public class ExternalTransferRequest {
    
    @NotNull(message = "From account ID is required")
    private UUID fromAccountId;
    
    @NotBlank(message = "Beneficiary name is required")
    @Size(max = 200, message = "Beneficiary name must not exceed 200 characters")
    private String beneficiaryName;
    
    @NotBlank(message = "Beneficiary account number is required")
    @Size(max = 50, message = "Beneficiary account number must not exceed 50 characters")
    private String beneficiaryAccountNumber;
    
    @NotBlank(message = "Beneficiary bank code is required")
    @Size(max = 20, message = "Beneficiary bank code must not exceed 20 characters")
    private String beneficiaryBankCode;
    
    @Size(max = 200, message = "Beneficiary bank name must not exceed 200 characters")
    private String beneficiaryBankName;
    
    @Size(max = 200, message = "Beneficiary address must not exceed 200 characters")
    private String beneficiaryAddress;
    
    @NotBlank(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 15, fraction = 4, message = "Amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal amount;
    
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
    
    @NotBlank(message = "Currency code is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    private String currencyCode = "USD";
    
    @DecimalMin(value = "0.0", message = "Exchange rate must not be negative")
    @Digits(integer = 10, fraction = 8, message = "Exchange rate must have at most 10 integer digits and 8 decimal places")
    private BigDecimal exchangeRate;
    
    @DecimalMin(value = "0.0", message = "Fee amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Fee amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal feeAmount = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.0", message = "Tax amount must not be negative")
    @Digits(integer = 15, fraction = 4, message = "Tax amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal taxAmount = BigDecimal.ZERO;
    
    @Size(max = 100, message = "External reference must not exceed 100 characters")
    private String externalReference;
    
    @Size(max = 50, message = "External system must not exceed 50 characters")
    private String externalSystem;
    
    @Size(max = 100, message = "SWIFT message ID must not exceed 100 characters")
    private String swiftMessageId;
    
    @Size(max = 100, message = "ISO message ID must not exceed 100 characters")
    private String isoMessageId;
    
    private LocalDateTime valueDate;
    
    private LocalDateTime expiryDate;
    
    @Size(max = 100, message = "Created by must not exceed 100 characters")
    private String createdBy;
    
    private Map<String, Object> metadata;
}
