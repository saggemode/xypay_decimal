package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.dto.BillPaymentRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Random;

@Service
public class BillPaymentProcessor {

    public PaymentResult processPayment(BillPaymentRequest request, Payment payment) {
        try {
            // Validate bill payment details
            if (!validateBillPayment(request)) {
                return new PaymentResult(false, "Invalid bill payment details",
                    "Bill validation failed", null, BigDecimal.ZERO, BigDecimal.ZERO,
                    "INVALID_BILL", "Bill payment validation failed");
            }

            // Simulate gateway processing
            String gatewayTransactionId = "BILL_" + request.getProvider() + "_" + System.currentTimeMillis();
            
            // Calculate fees (1% for bill payments)
            BigDecimal feeAmount = request.getAmount().multiply(new BigDecimal("0.01"));
            BigDecimal netAmount = request.getAmount().subtract(feeAmount);

            // Simulate processing delay
            Thread.sleep(2000);

            // Simulate success/failure (98% success rate for bill payments)
            boolean success = new Random().nextInt(100) < 98;
            
            if (success) {
                return new PaymentResult(true, "Bill payment processed successfully",
                    "Bill paid to " + request.getProvider(), gatewayTransactionId, feeAmount, netAmount);
            } else {
                return new PaymentResult(false, "Bill payment failed",
                    "Service unavailable or account not found", gatewayTransactionId, BigDecimal.ZERO, BigDecimal.ZERO,
                    "SERVICE_UNAVAILABLE", "Bill payment service temporarily unavailable");
            }

        } catch (Exception e) {
            return new PaymentResult(false, "Bill payment processing failed",
                "Gateway error: " + e.getMessage(), null, BigDecimal.ZERO, BigDecimal.ZERO,
                "GATEWAY_ERROR", e.getMessage());
        }
    }

    private boolean validateBillPayment(BillPaymentRequest request) {
        // Validate bill type
        if (request.getBillType() == null || 
            (!request.getBillType().equals("ELECTRICITY") && 
             !request.getBillType().equals("WATER") && 
             !request.getBillType().equals("INTERNET") && 
             !request.getBillType().equals("CABLE_TV") && 
             !request.getBillType().equals("TAX") && 
             !request.getBillType().equals("INSURANCE"))) {
            return false;
        }

        // Validate provider
        if (request.getProvider() == null || request.getProvider().trim().isEmpty()) {
            return false;
        }

        // Validate account number
        if (request.getAccountNumber() == null || request.getAccountNumber().trim().isEmpty()) {
            return false;
        }

        // Validate customer name
        if (request.getCustomerName() == null || request.getCustomerName().trim().isEmpty()) {
            return false;
        }

        // Additional validation for electricity bills
        if (request.getBillType().equals("ELECTRICITY")) {
            if (request.getMeterNumber() == null || request.getMeterNumber().trim().isEmpty()) {
                return false;
            }
        }

        return true;
    }
}
