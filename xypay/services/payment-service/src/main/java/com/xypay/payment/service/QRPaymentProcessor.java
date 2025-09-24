package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.dto.QRPaymentRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class QRPaymentProcessor {

    public PaymentResult processPayment(QRPaymentRequest request, Payment payment) {
        try {
            // Validate QR payment details
            if (!validateQRPayment(request)) {
                return new PaymentResult(false, "Invalid QR payment details",
                    "QR validation failed", null, BigDecimal.ZERO, BigDecimal.ZERO,
                    "INVALID_QR", "QR payment validation failed");
            }

            // Simulate gateway processing
            String gatewayTransactionId = "QR_" + request.getMerchantId() + "_" + System.currentTimeMillis();
            
            // Calculate fees (0.5% for QR payments)
            BigDecimal feeAmount = request.getAmount().multiply(new BigDecimal("0.005"));
            BigDecimal netAmount = request.getAmount().subtract(feeAmount);

            // Simulate processing delay
            Thread.sleep(500);

            // Simulate success/failure (99% success rate for QR payments)
            boolean success = new Random().nextInt(100) < 99;
            
            if (success) {
                return new PaymentResult(true, "QR payment processed successfully",
                    "Payment approved via QR", gatewayTransactionId, feeAmount, netAmount);
            } else {
                return new PaymentResult(false, "QR payment failed",
                    "QR code expired or invalid", gatewayTransactionId, BigDecimal.ZERO, BigDecimal.ZERO,
                    "QR_EXPIRED", "QR code has expired");
            }

        } catch (Exception e) {
            return new PaymentResult(false, "QR payment processing failed",
                "Gateway error: " + e.getMessage(), null, BigDecimal.ZERO, BigDecimal.ZERO,
                "GATEWAY_ERROR", e.getMessage());
        }
    }

    private boolean validateQRPayment(QRPaymentRequest request) {
        // Validate QR code data
        if (request.getQrCodeData() == null || request.getQrCodeData().trim().isEmpty()) {
            return false;
        }

        // Validate merchant ID
        if (request.getMerchantId() == null || request.getMerchantId().trim().isEmpty()) {
            return false;
        }

        // Validate merchant name
        if (request.getMerchantName() == null || request.getMerchantName().trim().isEmpty()) {
            return false;
        }

        // Basic QR code format validation (should contain merchant info)
        if (!request.getQrCodeData().contains(request.getMerchantId())) {
            return false;
        }

        return true;
    }
}
