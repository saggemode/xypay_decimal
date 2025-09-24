package com.xypay.compliance.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "fraud_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FraudAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "alert_reference", unique = true, nullable = false)
    private String alertReference;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "transaction_id")
    private UUID transactionId;

    @Column(name = "fraud_type", nullable = false)
    private String fraudType; // CARD_FRAUD, ACCOUNT_TAKEOVER, MONEY_LAUNDERING, IDENTITY_THEFT

    @Column(name = "risk_score", nullable = false)
    private BigDecimal riskScore;

    @Column(name = "risk_level", nullable = false)
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(name = "fraud_indicators")
    private String fraudIndicators; // JSON array of indicators

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "status", nullable = false)
    private String status = "OPEN"; // OPEN, INVESTIGATING, RESOLVED, FALSE_POSITIVE, CONFIRMED_FRAUD

    @Column(name = "severity", nullable = false)
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(name = "amount_involved")
    private BigDecimal amountInvolved;

    @Column(name = "currency")
    private String currency;

    @Column(name = "location")
    private String location;

    @Column(name = "device_fingerprint")
    private String deviceFingerprint;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "investigation_notes")
    private String investigationNotes;

    @Column(name = "resolution_notes")
    private String resolutionNotes;

    @Column(name = "alert_date", nullable = false)
    private LocalDateTime alertDate;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (alertDate == null) {
            alertDate = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
