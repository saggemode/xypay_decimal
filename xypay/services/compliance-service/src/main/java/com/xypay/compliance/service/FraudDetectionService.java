package com.xypay.compliance.service;

import com.xypay.compliance.domain.FraudAlert;
import com.xypay.compliance.dto.FraudDetectionRequest;
import com.xypay.compliance.dto.ComplianceResponse;
import com.xypay.compliance.repository.FraudAlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class FraudDetectionService {

    @Autowired
    private FraudAlertRepository fraudAlertRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public ComplianceResponse detectFraud(FraudDetectionRequest request) {
        try {
            // Perform fraud analysis
            FraudResult fraudResult = analyzeTransactionForFraud(request);

            ComplianceResponse response = new ComplianceResponse();
            response.setType("FRAUD");
            response.setRiskScore(fraudResult.getRiskScore());
            response.setRiskLevel(fraudResult.getRiskLevel());
            response.setFlags(fraudResult.getFraudIndicators());
            response.setDescription(fraudResult.getDescription());
            response.setRecommendation(fraudResult.getRecommendation());
            response.setRequiresReview(fraudResult.isRequiresReview());
            response.setAutoApproved(!fraudResult.isRequiresReview());
            response.setSuccess(true);
            response.setMessage("Fraud detection completed successfully");

            // Create fraud alert if risk is high
            if (fraudResult.isRequiresReview()) {
                FraudAlert alert = createFraudAlert(request, fraudResult);
                alert = fraudAlertRepository.save(alert);
                response.setId(alert.getId());
                response.setReference(alert.getAlertReference());

                // Publish fraud alert event
                publishFraudEvent("FRAUD_ALERT_CREATED", alert);
            }

            return response;

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    private FraudResult analyzeTransactionForFraud(FraudDetectionRequest request) {
        List<String> fraudIndicators = new ArrayList<>();
        BigDecimal riskScore = BigDecimal.ZERO;

        // Check for unusual location
        if (isUnusualLocation(request.getLocation())) {
            fraudIndicators.add("UNUSUAL_LOCATION");
            riskScore = riskScore.add(new BigDecimal("0.2"));
        }

        // Check for unusual timing
        if (isUnusualTiming(request.getTransactionDate())) {
            fraudIndicators.add("UNUSUAL_TIME");
            riskScore = riskScore.add(new BigDecimal("0.15"));
        }

        // Check for unusual amount
        if (isUnusualAmount(request.getAmount())) {
            fraudIndicators.add("UNUSUAL_AMOUNT");
            riskScore = riskScore.add(new BigDecimal("0.25"));
        }

        // Check for device mismatch
        if (isDeviceMismatch(request.getCustomerId(), request.getDeviceFingerprint())) {
            fraudIndicators.add("DEVICE_MISMATCH");
            riskScore = riskScore.add(new BigDecimal("0.3"));
        }

        // Check for rapid transactions
        if (isRapidTransaction(request.getCustomerId(), request.getTransactionDate())) {
            fraudIndicators.add("RAPID_TRANSACTIONS");
            riskScore = riskScore.add(new BigDecimal("0.2"));
        }

        // Check for high-risk merchant
        if (isHighRiskMerchant(request.getMerchantId())) {
            fraudIndicators.add("HIGH_RISK_MERCHANT");
            riskScore = riskScore.add(new BigDecimal("0.15"));
        }

        // Check for suspicious IP
        if (isSuspiciousIP(request.getIpAddress())) {
            fraudIndicators.add("SUSPICIOUS_IP");
            riskScore = riskScore.add(new BigDecimal("0.1"));
        }

        // Determine risk level and fraud type
        String riskLevel = determineRiskLevel(riskScore);
        String fraudType = determineFraudType(fraudIndicators);
        boolean requiresReview = riskScore.compareTo(new BigDecimal("0.7")) >= 0;

        String description = "Fraud analysis completed. Risk factors: " + String.join(", ", fraudIndicators);
        String recommendation = requiresReview ? "Transaction flagged for manual review" : "Transaction appears legitimate";

        return new FraudResult(riskScore, riskLevel, fraudIndicators, fraudType, description, recommendation, requiresReview);
    }

    private boolean isUnusualLocation(String location) {
        // Simplified check - in production, use customer's transaction history
        return location != null && (location.contains("Unknown") || location.contains("Proxy"));
    }

    private boolean isUnusualTiming(LocalDateTime transactionDate) {
        int hour = transactionDate.getHour();
        // Transactions between 1 AM and 5 AM are considered unusual
        return hour >= 1 && hour <= 5;
    }

    private boolean isUnusualAmount(BigDecimal amount) {
        // Check for amounts that are significantly higher than typical
        return amount.compareTo(new BigDecimal("50000.00")) > 0;
    }

    private boolean isDeviceMismatch(UUID customerId, String deviceFingerprint) {
        // Simplified check - in production, maintain device history per customer
        return deviceFingerprint == null || deviceFingerprint.contains("unknown");
    }

    private boolean isRapidTransaction(UUID customerId, LocalDateTime transactionDate) {
        // Simplified check - in production, check transaction frequency
        LocalDateTime oneHourAgo = transactionDate.minusHours(1);
        // This would typically query transaction history
        return false; // Simplified for demo
    }

    private boolean isHighRiskMerchant(String merchantId) {
        // Simplified check - in production, maintain merchant risk database
        return merchantId != null && merchantId.contains("HIGH_RISK");
    }

    private boolean isSuspiciousIP(String ipAddress) {
        // Simplified check - in production, use IP reputation services
        return ipAddress != null && (ipAddress.contains("tor") || ipAddress.contains("proxy"));
    }

    private String determineRiskLevel(BigDecimal riskScore) {
        if (riskScore.compareTo(new BigDecimal("0.9")) >= 0) {
            return "CRITICAL";
        } else if (riskScore.compareTo(new BigDecimal("0.7")) >= 0) {
            return "HIGH";
        } else if (riskScore.compareTo(new BigDecimal("0.4")) >= 0) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    private String determineFraudType(List<String> fraudIndicators) {
        if (fraudIndicators.contains("DEVICE_MISMATCH")) {
            return "ACCOUNT_TAKEOVER";
        } else if (fraudIndicators.contains("UNUSUAL_AMOUNT") && fraudIndicators.contains("RAPID_TRANSACTIONS")) {
            return "CARD_FRAUD";
        } else if (fraudIndicators.contains("UNUSUAL_LOCATION") && fraudIndicators.contains("SUSPICIOUS_IP")) {
            return "IDENTITY_THEFT";
        } else {
            return "GENERAL_FRAUD";
        }
    }

    private FraudAlert createFraudAlert(FraudDetectionRequest request, FraudResult fraudResult) {
        FraudAlert alert = new FraudAlert();
        alert.setCustomerId(request.getCustomerId());
        alert.setAccountId(request.getAccountId());
        alert.setTransactionId(request.getTransactionId());
        alert.setFraudType(fraudResult.getFraudType());
        alert.setRiskScore(fraudResult.getRiskScore());
        alert.setRiskLevel(fraudResult.getRiskLevel());
        alert.setFraudIndicators(String.join(",", fraudResult.getFraudIndicators()));
        alert.setDescription(fraudResult.getDescription());
        alert.setStatus("OPEN");
        alert.setSeverity(fraudResult.getRiskLevel());
        alert.setAmountInvolved(request.getAmount());
        alert.setCurrency(request.getCurrency());
        alert.setLocation(request.getLocation());
        alert.setDeviceFingerprint(request.getDeviceFingerprint());
        alert.setIpAddress(request.getIpAddress());
        alert.setAlertDate(LocalDateTime.now());
        alert.setAlertReference(generateAlertReference());

        return alert;
    }

    private String generateAlertReference() {
        return "FRAUD_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private ComplianceResponse createErrorResponse(String errorMessage) {
        ComplianceResponse response = new ComplianceResponse();
        response.setSuccess(false);
        response.setStatus("ERROR");
        response.setMessage(errorMessage);
        response.setErrorMessage(errorMessage);
        return response;
    }

    private void publishFraudEvent(String eventType, FraudAlert alert) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("alertId", alert.getId());
            event.put("alertReference", alert.getAlertReference());
            event.put("customerId", alert.getCustomerId());
            event.put("fraudType", alert.getFraudType());
            event.put("riskScore", alert.getRiskScore());
            event.put("riskLevel", alert.getRiskLevel());
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "compliance-service");

            kafkaTemplate.send("compliance-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish fraud event: " + e.getMessage());
        }
    }

    // Inner class for fraud result
    private static class FraudResult {
        private final BigDecimal riskScore;
        private final String riskLevel;
        private final List<String> fraudIndicators;
        private final String fraudType;
        private final String description;
        private final String recommendation;
        private final boolean requiresReview;

        public FraudResult(BigDecimal riskScore, String riskLevel, List<String> fraudIndicators, 
                          String fraudType, String description, String recommendation, boolean requiresReview) {
            this.riskScore = riskScore;
            this.riskLevel = riskLevel;
            this.fraudIndicators = fraudIndicators;
            this.fraudType = fraudType;
            this.description = description;
            this.recommendation = recommendation;
            this.requiresReview = requiresReview;
        }

        public BigDecimal getRiskScore() { return riskScore; }
        public String getRiskLevel() { return riskLevel; }
        public List<String> getFraudIndicators() { return fraudIndicators; }
        public String getFraudType() { return fraudType; }
        public String getDescription() { return description; }
        public String getRecommendation() { return recommendation; }
        public boolean isRequiresReview() { return requiresReview; }
    }
}
