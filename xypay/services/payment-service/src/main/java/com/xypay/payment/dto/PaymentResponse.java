package com.xypay.payment.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private UUID paymentId;
    private String paymentReference;
    private String status;
    private String message;
    private BigDecimal amount;
    private BigDecimal feeAmount;
    private BigDecimal netAmount;
    private String currency;
    private String paymentType;
    private String paymentMethod;
    private String gatewayTransactionId;
    private String externalReference;
    private LocalDateTime paymentDate;
    private LocalDateTime processedDate;
    private String merchantId;
    private String merchantName;
    private String channel;
    private String gatewayResponse;
    private boolean success;
    private String errorCode;
    private String errorMessage;
}
