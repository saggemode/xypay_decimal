package com.xypay.payment.service;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResult {
    private boolean success;
    private String message;
    private String gatewayResponse;
    private String gatewayTransactionId;
    private BigDecimal feeAmount;
    private BigDecimal netAmount;
    private String errorCode;
    private String errorMessage;

    public PaymentResult(boolean success, String message, String gatewayResponse) {
        this.success = success;
        this.message = message;
        this.gatewayResponse = gatewayResponse;
        this.feeAmount = BigDecimal.ZERO;
        this.netAmount = BigDecimal.ZERO;
    }
}
