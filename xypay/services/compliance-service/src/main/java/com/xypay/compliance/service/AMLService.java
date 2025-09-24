package com.xypay.compliance.service;

import com.xypay.compliance.domain.AMLTransaction;
import com.xypay.compliance.dto.AMLCheckRequest;
import com.xypay.compliance.dto.ComplianceResponse;
import com.xypay.compliance.repository.AMLTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AMLService {

    @Autowired
    private AMLTransactionRepository amlTransactionRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public ComplianceResponse performAMLCheck(AMLCheckRequest request) {
        try {
            // Create AML transaction record
            AMLTransaction amlTransaction = new AMLTransaction();
            amlTransaction.setTransactionId(request.getTransactionId());
            amlTransaction.setCustomerId(request.getCustomerId());
            amlTransaction.setAccountId(request.getAccountId());
            amlTransaction.setAmount(request.getAmount());
            amlTransaction.setCurrency(request.getCurrency());
            amlTransaction.setTransactionType(request.getTransactionType());
            amlTransaction.setTransactionDate(request.getTransactionDate());
            amlTransaction.setCounterpartyName(request.getCounterpartyName());
            amlTransaction.setCounterpartyAccount(request.getCounterpartyAccount());
            amlTransaction.setLocation(request.getLocation());
            amlTransaction.setChannel(request.getChannel());

            // Perform AML analysis
            AMLResult amlResult = analyzeTransaction(request);

            // Update AML transaction with results
            amlTransaction.setRiskScore(amlResult.getRiskScore());
            amlTransaction.setRiskLevel(amlResult.getRiskLevel());
            amlTransaction.setSuspiciousPatterns(String.join(",", amlResult.getSuspiciousPatterns()));
            amlTransaction.setStatus(amlResult.isRequiresReview() ? "PENDING" : "APPROVED");

            amlTransaction = amlTransactionRepository.save(amlTransaction);

            // Publish AML event
            publishAMLEvent("AML_CHECK_COMPLETED", amlTransaction);

            return createComplianceResponse(amlTransaction, amlResult);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    private AMLResult analyzeTransaction(AMLCheckRequest request) {
        List<String> suspiciousPatterns = new ArrayList<>();
        BigDecimal riskScore = BigDecimal.ZERO;

        // Check transaction amount thresholds
        if (request.getAmount().compareTo(new BigDecimal("100000.00")) >= 0) {
            suspiciousPatterns.add("HIGH_VALUE_TRANSACTION");
            riskScore = riskScore.add(new BigDecimal("0.3"));
        }

        // Check for round amounts
        if (isRoundAmount(request.getAmount())) {
            suspiciousPatterns.add("ROUND_AMOUNT_TRANSACTION");
            riskScore = riskScore.add(new BigDecimal("0.1"));
        }

        // Check transaction frequency (simplified)
        LocalDateTime startOfDay = request.getTransactionDate().withHour(0).withMinute(0).withSecond(0);
        Long dailyTransactionCount = amlTransactionRepository.countTransactionsByCustomerSince(
                request.getCustomerId(), startOfDay);
        
        if (dailyTransactionCount >= 10) {
            suspiciousPatterns.add("RAPID_SUCCESSIVE_TRANSACTIONS");
            riskScore = riskScore.add(new BigDecimal("0.2"));
        }

        // Check daily transaction volume
        BigDecimal dailyVolume = amlTransactionRepository.sumTransactionAmountsByCustomerSince(
                request.getCustomerId(), startOfDay);
        
        if (dailyVolume != null && dailyVolume.add(request.getAmount()).compareTo(new BigDecimal("500000.00")) >= 0) {
            suspiciousPatterns.add("HIGH_DAILY_VOLUME");
            riskScore = riskScore.add(new BigDecimal("0.25"));
        }

        // Check for cross-border transactions
        if (isCrossBorderTransaction(request.getLocation())) {
            suspiciousPatterns.add("CROSS_BORDER_TRANSACTION");
            riskScore = riskScore.add(new BigDecimal("0.15"));
        }

        // Check for unusual timing
        if (isUnusualTiming(request.getTransactionDate())) {
            suspiciousPatterns.add("UNUSUAL_TIMING");
            riskScore = riskScore.add(new BigDecimal("0.1"));
        }

        // Determine risk level
        String riskLevel = determineRiskLevel(riskScore);
        boolean requiresReview = riskScore.compareTo(new BigDecimal("0.5")) >= 0;

        return new AMLResult(riskScore, riskLevel, suspiciousPatterns, requiresReview);
    }

    private boolean isRoundAmount(BigDecimal amount) {
        // Check if amount is a round number (ends with 00)
        String amountStr = amount.toString();
        return amountStr.endsWith("00") || amountStr.endsWith("000");
    }

    private boolean isCrossBorderTransaction(String location) {
        // Simplified check - in production, use proper geolocation services
        return location != null && !location.contains("Nigeria");
    }

    private boolean isUnusualTiming(LocalDateTime transactionDate) {
        int hour = transactionDate.getHour();
        // Transactions between 11 PM and 5 AM are considered unusual
        return hour >= 23 || hour <= 5;
    }

    private String determineRiskLevel(BigDecimal riskScore) {
        if (riskScore.compareTo(new BigDecimal("0.8")) >= 0) {
            return "CRITICAL";
        } else if (riskScore.compareTo(new BigDecimal("0.6")) >= 0) {
            return "HIGH";
        } else if (riskScore.compareTo(new BigDecimal("0.3")) >= 0) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    private ComplianceResponse createComplianceResponse(AMLTransaction amlTransaction, AMLResult amlResult) {
        ComplianceResponse response = new ComplianceResponse();
        response.setId(amlTransaction.getId());
        response.setReference(amlTransaction.getTransactionId().toString());
        response.setType("AML");
        response.setStatus(amlTransaction.getStatus());
        response.setRiskScore(amlTransaction.getRiskScore());
        response.setRiskLevel(amlTransaction.getRiskLevel());
        response.setFlags(Arrays.asList(amlTransaction.getSuspiciousPatterns().split(",")));
        response.setDescription("AML check completed for transaction " + amlTransaction.getTransactionId());
        response.setRecommendation(amlResult.isRequiresReview() ? "Manual review required" : "Transaction approved");
        response.setRequiresReview(amlResult.isRequiresReview());
        response.setAutoApproved(!amlResult.isRequiresReview());
        response.setCreatedAt(amlTransaction.getCreatedAt());
        response.setSuccess(true);
        response.setMessage("AML check completed successfully");

        return response;
    }

    private ComplianceResponse createErrorResponse(String errorMessage) {
        ComplianceResponse response = new ComplianceResponse();
        response.setSuccess(false);
        response.setStatus("ERROR");
        response.setMessage(errorMessage);
        response.setErrorMessage(errorMessage);
        return response;
    }

    private void publishAMLEvent(String eventType, AMLTransaction amlTransaction) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("amlTransactionId", amlTransaction.getId());
            event.put("transactionId", amlTransaction.getTransactionId());
            event.put("customerId", amlTransaction.getCustomerId());
            event.put("riskScore", amlTransaction.getRiskScore());
            event.put("riskLevel", amlTransaction.getRiskLevel());
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "compliance-service");

            kafkaTemplate.send("compliance-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish AML event: " + e.getMessage());
        }
    }

    // Inner class for AML result
    private static class AMLResult {
        private final BigDecimal riskScore;
        private final String riskLevel;
        private final List<String> suspiciousPatterns;
        private final boolean requiresReview;

        public AMLResult(BigDecimal riskScore, String riskLevel, List<String> suspiciousPatterns, boolean requiresReview) {
            this.riskScore = riskScore;
            this.riskLevel = riskLevel;
            this.suspiciousPatterns = suspiciousPatterns;
            this.requiresReview = requiresReview;
        }

        public BigDecimal getRiskScore() { return riskScore; }
        public String getRiskLevel() { return riskLevel; }
        public List<String> getSuspiciousPatterns() { return suspiciousPatterns; }
        public boolean isRequiresReview() { return requiresReview; }
    }
}
