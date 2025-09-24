package com.xypay.payment.service;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.domain.enums.PaymentStatus;
import com.xypay.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class PaymentWebhookService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    /**
     * Send webhook notification for payment status change
     */
    public void sendWebhookNotification(Payment payment, String eventType) {
        if (payment.getWebhookUrl() == null || payment.getWebhookUrl().trim().isEmpty()) {
            return; // No webhook URL configured
        }

        CompletableFuture.runAsync(() -> {
            try {
                WebhookPayload payload = createWebhookPayload(payment, eventType);
                String signature = generateWebhookSignature(payload, getWebhookSecret(payment));
                
                HttpHeaders headers = new HttpHeaders();
                headers.set("Content-Type", "application/json");
                headers.set("X-Webhook-Signature", signature);
                headers.set("X-Webhook-Event", eventType);
                headers.set("X-Webhook-Timestamp", String.valueOf(System.currentTimeMillis()));
                headers.set("User-Agent", "XyPay-Webhook/1.0");

                HttpEntity<WebhookPayload> entity = new HttpEntity<>(payload, headers);
                
                ResponseEntity<String> response = restTemplate.exchange(
                    payment.getWebhookUrl(), HttpMethod.POST, entity, String.class);

                updateWebhookStatus(payment, true, response.getStatusCode().value(), null);
                publishWebhookEvent(payment, eventType, true, null);

            } catch (Exception e) {
                handleWebhookError(payment, eventType, e);
            }
        }, executorService);
    }

    /**
     * Retry failed webhook notifications
     */
    public void retryFailedWebhooks() {
        List<Payment> failedWebhooks = paymentRepository.findByWebhookStatusAndWebhookAttemptsLessThan("FAILED", 3);
        
        for (Payment payment : failedWebhooks) {
            if (shouldRetryWebhook(payment)) {
                sendWebhookNotification(payment, "payment.status.changed");
            }
        }
    }

    /**
     * Process incoming webhook from external service
     */
    public WebhookProcessingResult processIncomingWebhook(String webhookUrl, String signature, 
                                                         String eventType, String payload) {
        try {
            // Validate webhook signature
            if (!validateWebhookSignature(payload, signature, getWebhookSecretForUrl(webhookUrl))) {
                return new WebhookProcessingResult(false, "Invalid webhook signature", null);
            }

            // Parse webhook payload
            WebhookPayload webhookPayload = parseWebhookPayload(payload);
            
            // Find payment by reference or transaction ID
            Payment payment = findPaymentByWebhookData(webhookPayload);
            if (payment == null) {
                return new WebhookProcessingResult(false, "Payment not found", null);
            }

            // Update payment status based on webhook
            updatePaymentFromWebhook(payment, webhookPayload, eventType);
            
            // Publish webhook event
            publishWebhookEvent(payment, eventType, true, webhookPayload);

            return new WebhookProcessingResult(true, "Webhook processed successfully", payment);

        } catch (Exception e) {
            return new WebhookProcessingResult(false, "Webhook processing error: " + e.getMessage(), null);
        }
    }

    /**
     * Create webhook payload
     */
    private WebhookPayload createWebhookPayload(Payment payment, String eventType) {
        WebhookPayload payload = new WebhookPayload();
        payload.setEventType(eventType);
        payload.setPaymentId(payment.getId().toString());
        payload.setPaymentReference(payment.getPaymentReference());
        payload.setAccountId(payment.getAccountId().toString());
        payload.setCustomerId(payment.getCustomerId().toString());
        payload.setAmount(payment.getAmount());
        payload.setCurrency(payment.getCurrency().name());
        payload.setPaymentType(payment.getPaymentType().name());
        payload.setPaymentMethod(payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : null);
        payload.setStatus(payment.getStatus().name());
        payload.setGatewayTransactionId(payment.getGatewayTransactionId());
        payload.setMerchantId(payment.getMerchantId());
        payload.setMerchantName(payment.getMerchantName());
        payload.setChannel(payment.getChannel() != null ? payment.getChannel().name() : null);
        payload.setPaymentDate(payment.getPaymentDate());
        payload.setProcessedDate(payment.getProcessedDate());
        payload.setTimestamp(LocalDateTime.now());
        payload.setWebhookId(UUID.randomUUID().toString());
        
        return payload;
    }

    /**
     * Generate webhook signature
     */
    private String generateWebhookSignature(WebhookPayload payload, String secret) {
        try {
            String data = payload.toString();
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] signature = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return "sha256=" + Base64.getEncoder().encodeToString(signature);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate webhook signature", e);
        }
    }

    /**
     * Validate webhook signature
     */
    private boolean validateWebhookSignature(String payload, String signature, String secret) {
        try {
            String expectedSignature = generateWebhookSignature(parseWebhookPayload(payload), secret);
            return signature.equals(expectedSignature);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Parse webhook payload
     */
    private WebhookPayload parseWebhookPayload(String payload) {
        // In real implementation, this would parse JSON payload
        // For now, return a mock payload
        WebhookPayload webhookPayload = new WebhookPayload();
        // Parse JSON and populate fields
        return webhookPayload;
    }

    /**
     * Find payment by webhook data
     */
    private Payment findPaymentByWebhookData(WebhookPayload payload) {
        if (payload.getPaymentReference() != null) {
            return paymentRepository.findByPaymentReference(payload.getPaymentReference()).orElse(null);
        }
        if (payload.getGatewayTransactionId() != null) {
            return paymentRepository.findByGatewayTransactionId(payload.getGatewayTransactionId()).orElse(null);
        }
        return null;
    }

    /**
     * Update payment from webhook
     */
    private void updatePaymentFromWebhook(Payment payment, WebhookPayload payload, String eventType) {
        // Update payment status based on webhook event
        if ("payment.completed".equals(eventType)) {
            payment.setStatus(PaymentStatus.COMPLETED);
        } else if ("payment.failed".equals(eventType)) {
            payment.setStatus(PaymentStatus.FAILED);
        } else if ("payment.cancelled".equals(eventType)) {
            payment.setStatus(PaymentStatus.CANCELLED);
        } else if ("payment.refunded".equals(eventType)) {
            payment.setStatus(PaymentStatus.REFUNDED);
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);
    }

    /**
     * Update webhook status
     */
    private void updateWebhookStatus(Payment payment, boolean success, int statusCode, String errorMessage) {
        payment.setWebhookAttempts(payment.getWebhookAttempts() + 1);
        payment.setWebhookLastAttempt(LocalDateTime.now());
        
        if (success) {
            payment.setWebhookStatus("DELIVERED");
        } else {
            payment.setWebhookStatus("FAILED");
            if (errorMessage != null) {
                payment.setErrorMessage(errorMessage);
            }
        }
        
        paymentRepository.save(payment);
    }

    /**
     * Handle webhook error
     */
    private void handleWebhookError(Payment payment, String eventType, Exception e) {
        updateWebhookStatus(payment, false, 0, e.getMessage());
        publishWebhookEvent(payment, eventType, false, e.getMessage());
    }

    /**
     * Check if webhook should be retried
     */
    private boolean shouldRetryWebhook(Payment payment) {
        if (payment.getWebhookAttempts() >= 3) {
            return false; // Max retries exceeded
        }
        
        if (payment.getWebhookLastAttempt() == null) {
            return true; // Never attempted
        }
        
        // Retry after exponential backoff
        long minutesSinceLastAttempt = java.time.Duration.between(
            payment.getWebhookLastAttempt(), LocalDateTime.now()).toMinutes();
        
        int retryDelayMinutes = (int) Math.pow(2, payment.getWebhookAttempts()); // 2, 4, 8 minutes
        return minutesSinceLastAttempt >= retryDelayMinutes;
    }

    /**
     * Get webhook secret for payment
     */
    private String getWebhookSecret(Payment payment) {
        // In real implementation, this would retrieve from configuration or database
        return "webhook-secret-key";
    }

    /**
     * Get webhook secret for URL
     */
    private String getWebhookSecretForUrl(String webhookUrl) {
        // In real implementation, this would retrieve from configuration based on URL
        return "webhook-secret-key";
    }

    /**
     * Publish webhook event to Kafka
     */
    private void publishWebhookEvent(Payment payment, String eventType, boolean success, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "WEBHOOK_" + eventType.toUpperCase());
            event.put("paymentId", payment.getId());
            event.put("paymentReference", payment.getPaymentReference());
            event.put("webhookUrl", payment.getWebhookUrl());
            event.put("success", success);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "payment-webhook-service");

            kafkaTemplate.send("webhook-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish webhook event: " + e.getMessage());
        }
    }

    /**
     * Webhook payload class
     */
    public static class WebhookPayload {
        private String eventType;
        private String paymentId;
        private String paymentReference;
        private String accountId;
        private String customerId;
        private java.math.BigDecimal amount;
        private String currency;
        private String paymentType;
        private String paymentMethod;
        private String status;
        private String gatewayTransactionId;
        private String merchantId;
        private String merchantName;
        private String channel;
        private LocalDateTime paymentDate;
        private LocalDateTime processedDate;
        private LocalDateTime timestamp;
        private String webhookId;

        // Getters and setters
        public String getEventType() { return eventType; }
        public void setEventType(String eventType) { this.eventType = eventType; }
        
        public String getPaymentId() { return paymentId; }
        public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
        
        public String getPaymentReference() { return paymentReference; }
        public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
        
        public String getAccountId() { return accountId; }
        public void setAccountId(String accountId) { this.accountId = accountId; }
        
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
        
        public java.math.BigDecimal getAmount() { return amount; }
        public void setAmount(java.math.BigDecimal amount) { this.amount = amount; }
        
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        
        public String getPaymentType() { return paymentType; }
        public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
        
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getGatewayTransactionId() { return gatewayTransactionId; }
        public void setGatewayTransactionId(String gatewayTransactionId) { this.gatewayTransactionId = gatewayTransactionId; }
        
        public String getMerchantId() { return merchantId; }
        public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
        
        public String getMerchantName() { return merchantName; }
        public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
        
        public String getChannel() { return channel; }
        public void setChannel(String channel) { this.channel = channel; }
        
        public LocalDateTime getPaymentDate() { return paymentDate; }
        public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
        
        public LocalDateTime getProcessedDate() { return processedDate; }
        public void setProcessedDate(LocalDateTime processedDate) { this.processedDate = processedDate; }
        
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
        
        public String getWebhookId() { return webhookId; }
        public void setWebhookId(String webhookId) { this.webhookId = webhookId; }

        @Override
        public String toString() {
            return "WebhookPayload{" +
                    "eventType='" + eventType + '\'' +
                    ", paymentId='" + paymentId + '\'' +
                    ", paymentReference='" + paymentReference + '\'' +
                    ", accountId='" + accountId + '\'' +
                    ", customerId='" + customerId + '\'' +
                    ", amount=" + amount +
                    ", currency='" + currency + '\'' +
                    ", paymentType='" + paymentType + '\'' +
                    ", paymentMethod='" + paymentMethod + '\'' +
                    ", status='" + status + '\'' +
                    ", gatewayTransactionId='" + gatewayTransactionId + '\'' +
                    ", merchantId='" + merchantId + '\'' +
                    ", merchantName='" + merchantName + '\'' +
                    ", channel='" + channel + '\'' +
                    ", paymentDate=" + paymentDate +
                    ", processedDate=" + processedDate +
                    ", timestamp=" + timestamp +
                    ", webhookId='" + webhookId + '\'' +
                    '}';
        }
    }

    /**
     * Webhook processing result class
     */
    public static class WebhookProcessingResult {
        private final boolean success;
        private final String message;
        private final Payment payment;

        public WebhookProcessingResult(boolean success, String message, Payment payment) {
            this.success = success;
            this.message = message;
            this.payment = payment;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Payment getPayment() {
            return payment;
        }
    }
}
