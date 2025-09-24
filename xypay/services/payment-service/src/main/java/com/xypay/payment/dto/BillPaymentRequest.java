package com.xypay.payment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillPaymentRequest {

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "Bill type is required")
    private String billType; // ELECTRICITY, WATER, INTERNET, CABLE_TV, TAX, INSURANCE

    @NotBlank(message = "Provider is required")
    private String provider; // PHCN, LAGOS_WATER, MTN, GLO, etc.

    @NotBlank(message = "Account number is required")
    private String accountNumber; // Customer's account number with the provider

    @NotBlank(message = "Customer name is required")
    private String customerName;

    private String description;

    private String merchantId;

    private String merchantName;

    private String channel = "WEB"; // WEB, MOBILE, POS

    private String deviceFingerprint;

    private String ipAddress;

    private String location;

    // Bill-specific fields
    private String meterNumber; // For electricity bills
    private String serviceAddress; // Service address
    private String referenceNumber; // Provider's reference number
}
