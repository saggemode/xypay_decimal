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
public class QRPaymentRequest {

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "QR code data is required")
    private String qrCodeData;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Merchant name is required")
    private String merchantName;

    private String description;

    private String channel = "MOBILE"; // MOBILE, WEB

    private String deviceFingerprint;

    private String ipAddress;

    private String location;

    // QR-specific fields
    private String qrType; // STATIC, DYNAMIC
    private String terminalId; // POS terminal ID
    private String storeId; // Store identifier
}
