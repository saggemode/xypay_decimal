package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.dto.MobileMoneyRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class MobileMoneyProcessor {

    public PaymentResult processPayment(MobileMoneyRequest request, Payment payment) {
        try {
            // Validate mobile money account
            if (!validateMobileMoneyAccount(request)) {
                return new PaymentResult(false, "Invalid mobile money account",
                    "Account validation failed", null, BigDecimal.ZERO, BigDecimal.ZERO,
                    "INVALID_ACCOUNT", "Mobile money account validation failed");
            }

            // Simulate gateway processing
            String gatewayTransactionId = "MM_" + request.getProvider() + "_" + System.currentTimeMillis();
            
            // Calculate fees (1.5% for mobile money)
            BigDecimal feeAmount = request.getAmount().multiply(new BigDecimal("0.015"));
            BigDecimal netAmount = request.getAmount().subtract(feeAmount);

            // Simulate processing delay
            Thread.sleep(1500);

            // Simulate success/failure (95% success rate for mobile money)
            boolean success = new Random().nextInt(100) < 95;
            
            if (success) {
                return new PaymentResult(true, "Mobile money payment processed successfully",
                    "Payment approved by " + request.getProvider(), gatewayTransactionId, feeAmount, netAmount);
            } else {
                return new PaymentResult(false, "Mobile money payment failed",
                    "Insufficient balance or network error", gatewayTransactionId, BigDecimal.ZERO, BigDecimal.ZERO,
                    "INSUFFICIENT_BALANCE", "Insufficient mobile money balance");
            }

        } catch (Exception e) {
            return new PaymentResult(false, "Mobile money processing failed",
                "Gateway error: " + e.getMessage(), null, BigDecimal.ZERO, BigDecimal.ZERO,
                "GATEWAY_ERROR", e.getMessage());
        }
    }

    private boolean validateMobileMoneyAccount(MobileMoneyRequest request) {
        // Validate provider
        if (request.getProvider() == null || 
            (!request.getProvider().equals("MTN") && 
             !request.getProvider().equals("AIRTEL") && 
             !request.getProvider().equals("GLO") && 
             !request.getProvider().equals("9MOBILE"))) {
            return false;
        }

        // Validate phone number format
        if (request.getPhoneNumber() == null || 
            !request.getPhoneNumber().matches("^\\+?[1-9]\\d{1,14}$")) {
            return false;
        }

        // Validate account name
        if (request.getAccountName() == null || request.getAccountName().trim().isEmpty()) {
            return false;
        }

        return true;
    }
}
