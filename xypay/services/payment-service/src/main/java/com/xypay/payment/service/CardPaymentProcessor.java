package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.dto.CardPaymentRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class CardPaymentProcessor {

    public PaymentResult processPayment(CardPaymentRequest request, Payment payment) {
        try {
            // Simulate card validation
            if (!validateCard(request)) {
                return new PaymentResult(false, "Invalid card details", 
                    "Card validation failed", null, BigDecimal.ZERO, BigDecimal.ZERO, 
                    "INVALID_CARD", "Card validation failed");
            }

            // Simulate gateway processing
            String gatewayTransactionId = "GTX_" + System.currentTimeMillis() + "_" + new Random().nextInt(1000);
            
            // Calculate fees (2.5% for card payments)
            BigDecimal feeAmount = request.getAmount().multiply(new BigDecimal("0.025"));
            BigDecimal netAmount = request.getAmount().subtract(feeAmount);

            // Simulate processing delay
            Thread.sleep(1000);

            // Simulate success/failure (90% success rate)
            boolean success = new Random().nextInt(100) < 90;
            
            if (success) {
                return new PaymentResult(true, "Card payment processed successfully",
                    "Payment approved", gatewayTransactionId, feeAmount, netAmount);
            } else {
                return new PaymentResult(false, "Card payment declined",
                    "Payment declined by issuer", gatewayTransactionId, BigDecimal.ZERO, BigDecimal.ZERO,
                    "DECLINED", "Payment declined by card issuer");
            }

        } catch (Exception e) {
            return new PaymentResult(false, "Payment processing failed",
                "Gateway error: " + e.getMessage(), null, BigDecimal.ZERO, BigDecimal.ZERO,
                "GATEWAY_ERROR", e.getMessage());
        }
    }

    private boolean validateCard(CardPaymentRequest request) {
        // Basic card validation
        if (request.getCardNumber() == null || request.getCardNumber().length() < 13) {
            return false;
        }

        // Validate expiry date
        if (request.getExpiryDate() == null || !request.getExpiryDate().matches("^(0[1-9]|1[0-2])/([0-9]{2})$")) {
            return false;
        }

        // Validate CVV
        if (request.getCvv() == null || !request.getCvv().matches("^[0-9]{3,4}$")) {
            return false;
        }

        // Simulate Luhn algorithm validation
        return validateLuhnAlgorithm(request.getCardNumber());
    }

    private boolean validateLuhnAlgorithm(String cardNumber) {
        int sum = 0;
        boolean alternate = false;
        
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(cardNumber.substring(i, i + 1));
            
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            
            sum += n;
            alternate = !alternate;
        }
        
        return (sum % 10) == 0;
    }
}
