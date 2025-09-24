package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "regulatory_requirements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegulatoryRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "requirement_code", unique = true, nullable = false)
    private String requirementCode;

    @Column(name = "requirement_name", nullable = false)
    private String requirementName;

    @Column(name = "requirement_description")
    private String requirementDescription;

    @Column(name = "regulatory_authority", nullable = false)
    private String regulatoryAuthority; // CBN, SEC, NDIC, etc.

    @Column(name = "reporting_frequency", nullable = false)
    private String reportingFrequency; // DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUALLY

    @Column(name = "reporting_deadline_days")
    private Integer reportingDeadlineDays;

    @Column(name = "report_format")
    private String reportFormat; // PDF, EXCEL, CSV, XML

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory = true;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "penalty_amount")
    private java.math.BigDecimal penaltyAmount;

    @Column(name = "penalty_currency")
    private String penaltyCurrency = "NGN";

    @Column(name = "escalation_levels")
    private String escalationLevels; // JSON array of escalation rules

    @Column(name = "data_requirements")
    private String dataRequirements; // JSON array of required data fields

    @Column(name = "validation_rules")
    private String validationRules; // JSON array of validation rules

    @Column(name = "approval_workflow")
    private String approvalWorkflow; // JSON workflow configuration

    @Column(name = "notification_settings")
    private String notificationSettings; // JSON notification configuration

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
