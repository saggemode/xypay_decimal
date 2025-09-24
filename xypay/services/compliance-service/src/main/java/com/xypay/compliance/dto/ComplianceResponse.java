package com.xypay.compliance.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceResponse {

    private UUID id;
    private String reference;
    private String type; // AML, FRAUD, KYC, SANCTIONS
    private String status;
    private BigDecimal riskScore;
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
    private List<String> flags;
    private String description;
    private String recommendation;
    private boolean requiresReview;
    private boolean autoApproved;
    private String reviewerNotes;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private boolean success;
    private String message;
    private String errorCode;
    private String errorMessage;
}
