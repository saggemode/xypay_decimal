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
public class MobileMoneyRequest {

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    private String currency;

    @NotBlank(message = "Provider is required")
    private String provider; // MTN, AIRTEL, GLO, 9MOBILE

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    private String phoneNumber;

    @NotBlank(message = "Account name is required")
    private String accountName;

    private String description;

    private String merchantId;

    private String merchantName;

    private String channel = "MOBILE"; // MOBILE, WEB, POS

    private String deviceFingerprint;

    private String ipAddress;

    private String location;

    private String pin; // For mobile money PIN verification
}
