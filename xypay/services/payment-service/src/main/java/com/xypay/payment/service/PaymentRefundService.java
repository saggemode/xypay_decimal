package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.domain.enums.*;
import com.xypay.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentRefundService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentGatewayService paymentGatewayService;

    @Autowired
    private PaymentWebhookService paymentWebhookService;

    @Autowired
    private PaymentValidationService paymentValidationService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Process full refund for a payment
     */
    public RefundResult processFullRefund(UUID paymentId, String reason, String requestedBy) {
        try {
            Payment originalPayment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Validate refund eligibility
            RefundValidationResult validation = validateRefundEligibility(originalPayment, originalPayment.getAmount());
            if (!validation.isValid()) {
                return new RefundResult(false, validation.getErrorMessage(), null, null);
            }

            // Create refund payment record
            Payment refundPayment = createRefundPayment(originalPayment, originalPayment.getAmount(), reason, requestedBy);

            // Process refund through gateway
            PaymentGatewayService.GatewayResponse gatewayResponse = paymentGatewayService.refundPayment(
                    originalPayment, originalPayment.getAmount(), reason);

            // Update refund payment with gateway response
            updateRefundPaymentWithGatewayResponse(refundPayment, gatewayResponse);

            // Update original payment
            updateOriginalPaymentForRefund(originalPayment, originalPayment.getAmount());

            // Send webhook notification
            paymentWebhookService.sendWebhookNotification(refundPayment, "payment.refunded");

            // Publish refund event
            publishRefundEvent(refundPayment, "FULL_REFUND_PROCESSED");

            return new RefundResult(true, "Full refund processed successfully", refundPayment, gatewayResponse);

        } catch (Exception e) {
            return new RefundResult(false, "Refund processing error: " + e.getMessage(), null, null);
        }
    }

    /**
     * Process partial refund for a payment
     */
    public RefundResult processPartialRefund(UUID paymentId, BigDecimal refundAmount, String reason, String requestedBy) {
        try {
            Payment originalPayment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Validate refund eligibility
            RefundValidationResult validation = validateRefundEligibility(originalPayment, refundAmount);
            if (!validation.isValid()) {
                return new RefundResult(false, validation.getErrorMessage(), null, null);
            }

            // Create refund payment record
            Payment refundPayment = createRefundPayment(originalPayment, refundAmount, reason, requestedBy);

            // Process refund through gateway
            PaymentGatewayService.GatewayResponse gatewayResponse = paymentGatewayService.refundPayment(
                    originalPayment, refundAmount, reason);

            // Update refund payment with gateway response
            updateRefundPaymentWithGatewayResponse(refundPayment, gatewayResponse);

            // Update original payment
            updateOriginalPaymentForRefund(originalPayment, refundAmount);

            // Send webhook notification
            paymentWebhookService.sendWebhookNotification(refundPayment, "payment.partially_refunded");

            // Publish refund event
            publishRefundEvent(refundPayment, "PARTIAL_REFUND_PROCESSED");

            return new RefundResult(true, "Partial refund processed successfully", refundPayment, gatewayResponse);

        } catch (Exception e) {
            return new RefundResult(false, "Refund processing error: " + e.getMessage(), null, null);
        }
    }

    /**
     * Process automatic refund for failed payment
     */
    public RefundResult processAutomaticRefund(UUID paymentId, String reason) {
        try {
            Payment originalPayment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Only process automatic refunds for failed payments
            if (!originalPayment.getStatus().isFailure()) {
                return new RefundResult(false, "Automatic refund only available for failed payments", null, null);
            }

            // Create automatic refund payment record
            Payment refundPayment = createRefundPayment(originalPayment, originalPayment.getAmount(), 
                    "Automatic refund: " + reason, "SYSTEM");

            // Update refund payment status
            refundPayment.setStatus(PaymentStatus.REFUND_COMPLETED);
            refundPayment.setProcessedDate(LocalDateTime.now());
            paymentRepository.save(refundPayment);

            // Update original payment
            updateOriginalPaymentForRefund(originalPayment, originalPayment.getAmount());

            // Send webhook notification
            paymentWebhookService.sendWebhookNotification(refundPayment, "payment.automatically_refunded");

            // Publish refund event
            publishRefundEvent(refundPayment, "AUTOMATIC_REFUND_PROCESSED");

            return new RefundResult(true, "Automatic refund processed successfully", refundPayment, null);

        } catch (Exception e) {
            return new RefundResult(false, "Automatic refund processing error: " + e.getMessage(), null, null);
        }
    }

    /**
     * Cancel a pending refund
     */
    public RefundResult cancelRefund(UUID refundPaymentId, String reason, String cancelledBy) {
        try {
            Payment refundPayment = paymentRepository.findById(refundPaymentId)
                    .orElseThrow(() -> new RuntimeException("Refund payment not found"));

            // Check if refund can be cancelled
            if (!refundPayment.getStatus().isPending()) {
                return new RefundResult(false, "Only pending refunds can be cancelled", null, null);
            }

            // Update refund payment status
            refundPayment.setStatus(PaymentStatus.CANCELLED);
            refundPayment.setErrorMessage("Refund cancelled: " + reason);
            refundPayment.setUpdatedAt(LocalDateTime.now());
            refundPayment.setUpdatedBy(cancelledBy);
            paymentRepository.save(refundPayment);

            // Send webhook notification
            paymentWebhookService.sendWebhookNotification(refundPayment, "payment.refund_cancelled");

            // Publish refund event
            publishRefundEvent(refundPayment, "REFUND_CANCELLED");

            return new RefundResult(true, "Refund cancelled successfully", refundPayment, null);

        } catch (Exception e) {
            return new RefundResult(false, "Refund cancellation error: " + e.getMessage(), null, null);
        }
    }

    /**
     * Get refund history for a payment
     */
    public List<Payment> getRefundHistory(UUID originalPaymentId) {
        return paymentRepository.findByParentPaymentIdOrderByCreatedAtDesc(originalPaymentId);
    }

    /**
     * Get refund summary for a payment
     */
    public RefundSummary getRefundSummary(UUID originalPaymentId) {
        List<Payment> refunds = getRefundHistory(originalPaymentId);
        
        BigDecimal totalRefunded = refunds.stream()
                .filter(refund -> refund.getStatus().isSuccess())
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalRefundedAbs = totalRefunded.abs(); // Convert negative amounts to positive
        
        Payment originalPayment = paymentRepository.findById(originalPaymentId).orElse(null);
        BigDecimal originalAmount = originalPayment != null ? originalPayment.getAmount() : BigDecimal.ZERO;
        
        BigDecimal remainingRefundable = originalAmount.subtract(totalRefundedAbs);
        boolean isFullyRefunded = remainingRefundable.compareTo(BigDecimal.ZERO) <= 0;
        
        return new RefundSummary(originalPaymentId, originalAmount, totalRefundedAbs, 
                remainingRefundable, isFullyRefunded, refunds.size());
    }

    /**
     * Validate refund eligibility
     */
    private RefundValidationResult validateRefundEligibility(Payment originalPayment, BigDecimal refundAmount) {
        List<String> errors = new ArrayList<>();

        // Check if payment exists and is completed
        if (originalPayment == null) {
            errors.add("Original payment not found");
            return new RefundValidationResult(false, String.join(", ", errors));
        }

        if (!originalPayment.getStatus().isSuccess()) {
            errors.add("Only completed payments can be refunded");
        }

        // Check if refund amount is valid
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Refund amount must be greater than zero");
        }

        if (refundAmount.compareTo(originalPayment.getAmount()) > 0) {
            errors.add("Refund amount cannot exceed original payment amount");
        }

        // Check if payment type supports refunds
        if (!supportsRefund(originalPayment.getPaymentType())) {
            errors.add("Refunds not supported for this payment type");
        }

        // Check existing refunds
        RefundSummary summary = getRefundSummary(originalPayment.getId());
        if (refundAmount.compareTo(summary.getRemainingRefundable()) > 0) {
            errors.add("Refund amount exceeds remaining refundable amount");
        }

        // Check refund limits
        if (summary.getRefundCount() >= 5) {
            errors.add("Maximum number of refunds (5) exceeded");
        }

        return new RefundValidationResult(errors.isEmpty(), String.join(", ", errors));
    }

    /**
     * Check if payment type supports refunds
     */
    private boolean supportsRefund(PaymentType paymentType) {
        return paymentType.isCardPayment() || paymentType.isMobileMoneyPayment() || 
               paymentType.isDigitalWallet() || paymentType.isBankTransfer();
    }

    /**
     * Create refund payment record
     */
    private Payment createRefundPayment(Payment originalPayment, BigDecimal refundAmount, String reason, String requestedBy) {
        Payment refundPayment = new Payment();
        refundPayment.setParentPaymentId(originalPayment.getId());
        refundPayment.setAccountId(originalPayment.getAccountId());
        refundPayment.setCustomerId(originalPayment.getCustomerId());
        refundPayment.setAmount(refundAmount.negate()); // Negative amount for refund
        refundPayment.setCurrency(originalPayment.getCurrency());
        refundPayment.setPaymentType(PaymentType.REFUND);
        refundPayment.setPaymentMethod(originalPayment.getPaymentMethod());
        refundPayment.setStatus(PaymentStatus.REFUND_PENDING);
        refundPayment.setChannel(originalPayment.getChannel());
        refundPayment.setDescription("Refund: " + reason);
        refundPayment.setMerchantId(originalPayment.getMerchantId());
        refundPayment.setMerchantName(originalPayment.getMerchantName());
        refundPayment.setExternalReference(originalPayment.getExternalReference());
        refundPayment.setGatewayName(originalPayment.getGatewayName());
        refundPayment.setDeviceFingerprint(originalPayment.getDeviceFingerprint());
        refundPayment.setIpAddress(originalPayment.getIpAddress());
        refundPayment.setLocation(originalPayment.getLocation());
        refundPayment.setUserAgent(originalPayment.getUserAgent());
        refundPayment.setPaymentDate(LocalDateTime.now());
        refundPayment.setWebhookUrl(originalPayment.getWebhookUrl());
        refundPayment.setCreatedBy(requestedBy);
        refundPayment.setPaymentReference(generateRefundReference(originalPayment.getPaymentReference()));

        return paymentRepository.save(refundPayment);
    }

    /**
     * Update refund payment with gateway response
     */
    private void updateRefundPaymentWithGatewayResponse(Payment refundPayment, PaymentGatewayService.GatewayResponse gatewayResponse) {
        refundPayment.setGatewayResponse(gatewayResponse.getRawResponse());
        refundPayment.setGatewayTransactionId(gatewayResponse.getTransactionId());
        refundPayment.setGatewayCode(gatewayResponse.getResponseCode());
        
        if (gatewayResponse.isSuccess()) {
            refundPayment.setStatus(PaymentStatus.REFUND_COMPLETED);
            refundPayment.setProcessedDate(LocalDateTime.now());
        } else {
            refundPayment.setStatus(PaymentStatus.REFUND_FAILED);
            refundPayment.setErrorMessage(gatewayResponse.getMessage());
        }
        
        refundPayment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(refundPayment);
    }

    /**
     * Update original payment for refund
     */
    private void updateOriginalPaymentForRefund(Payment originalPayment, BigDecimal refundAmount) {
        // Update refund amount and count
        BigDecimal currentRefundAmount = originalPayment.getRefundAmount() != null ? 
                originalPayment.getRefundAmount() : BigDecimal.ZERO;
        originalPayment.setRefundAmount(currentRefundAmount.add(refundAmount));
        originalPayment.setRefundCount(originalPayment.getRefundCount() + 1);

        // Update status if fully refunded
        if (originalPayment.getRefundAmount().compareTo(originalPayment.getAmount()) >= 0) {
            originalPayment.setStatus(PaymentStatus.REFUNDED);
        } else {
            originalPayment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }

        originalPayment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(originalPayment);
    }

    /**
     * Generate refund reference
     */
    private String generateRefundReference(String originalReference) {
        return "REF_" + originalReference + "_" + System.currentTimeMillis();
    }

    /**
     * Publish refund event
     */
    private void publishRefundEvent(Payment refundPayment, String eventType) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("refundPaymentId", refundPayment.getId());
            event.put("originalPaymentId", refundPayment.getParentPaymentId());
            event.put("paymentReference", refundPayment.getPaymentReference());
            event.put("accountId", refundPayment.getAccountId());
            event.put("customerId", refundPayment.getCustomerId());
            event.put("refundAmount", refundPayment.getAmount());
            event.put("currency", refundPayment.getCurrency());
            event.put("status", refundPayment.getStatus());
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "payment-refund-service");

            kafkaTemplate.send("refund-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish refund event: " + e.getMessage());
        }
    }

    /**
     * Refund validation result class
     */
    public static class RefundValidationResult {
        private final boolean valid;
        private final String errorMessage;

        public RefundValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    /**
     * Refund result class
     */
    public static class RefundResult {
        private final boolean success;
        private final String message;
        private final Payment refundPayment;
        private final PaymentGatewayService.GatewayResponse gatewayResponse;

        public RefundResult(boolean success, String message, Payment refundPayment, 
                          PaymentGatewayService.GatewayResponse gatewayResponse) {
            this.success = success;
            this.message = message;
            this.refundPayment = refundPayment;
            this.gatewayResponse = gatewayResponse;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Payment getRefundPayment() {
            return refundPayment;
        }

        public PaymentGatewayService.GatewayResponse getGatewayResponse() {
            return gatewayResponse;
        }
    }

    /**
     * Refund summary class
     */
    public static class RefundSummary {
        private final UUID originalPaymentId;
        private final BigDecimal originalAmount;
        private final BigDecimal totalRefunded;
        private final BigDecimal remainingRefundable;
        private final boolean isFullyRefunded;
        private final int refundCount;

        public RefundSummary(UUID originalPaymentId, BigDecimal originalAmount, BigDecimal totalRefunded,
                           BigDecimal remainingRefundable, boolean isFullyRefunded, int refundCount) {
            this.originalPaymentId = originalPaymentId;
            this.originalAmount = originalAmount;
            this.totalRefunded = totalRefunded;
            this.remainingRefundable = remainingRefundable;
            this.isFullyRefunded = isFullyRefunded;
            this.refundCount = refundCount;
        }

        public UUID getOriginalPaymentId() {
            return originalPaymentId;
        }

        public BigDecimal getOriginalAmount() {
            return originalAmount;
        }

        public BigDecimal getTotalRefunded() {
            return totalRefunded;
        }

        public BigDecimal getRemainingRefundable() {
            return remainingRefundable;
        }

        public boolean isFullyRefunded() {
            return isFullyRefunded;
        }

        public int getRefundCount() {
            return refundCount;
        }
    }
}
