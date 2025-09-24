package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "compliance_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "report_type", nullable = false)
    private String reportType; // REGULATORY, INTERNAL, AUDIT, RISK, PORTFOLIO

    @Column(name = "report_name", nullable = false)
    private String reportName;

    @Column(name = "report_description")
    private String reportDescription;

    @Column(name = "reporting_period_start", nullable = false)
    private LocalDate reportingPeriodStart;

    @Column(name = "reporting_period_end", nullable = false)
    private LocalDate reportingPeriodEnd;

    @Column(name = "report_status", nullable = false)
    private String reportStatus = "DRAFT"; // DRAFT, GENERATED, APPROVED, SUBMITTED, REJECTED

    @Column(name = "regulatory_authority")
    private String regulatoryAuthority; // CBN, SEC, NDIC, etc.

    @Column(name = "reporting_frequency")
    private String reportingFrequency; // DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUALLY

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "submission_date")
    private LocalDate submissionDate;

    @Column(name = "total_loans")
    private Long totalLoans;

    @Column(name = "total_exposure")
    private BigDecimal totalExposure;

    @Column(name = "performing_loans")
    private Long performingLoans;

    @Column(name = "non_performing_loans")
    private Long nonPerformingLoans;

    @Column(name = "overdue_loans")
    private Long overdueLoans;

    @Column(name = "default_rate")
    private BigDecimal defaultRate;

    @Column(name = "provision_for_losses")
    private BigDecimal provisionForLosses;

    @Column(name = "capital_adequacy_ratio")
    private BigDecimal capitalAdequacyRatio;

    @Column(name = "liquidity_ratio")
    private BigDecimal liquidityRatio;

    @Column(name = "concentration_risk")
    private BigDecimal concentrationRisk;

    @Column(name = "sector_distribution")
    private String sectorDistribution; // JSON

    @Column(name = "geographic_distribution")
    private String geographicDistribution; // JSON

    @Column(name = "risk_distribution")
    private String riskDistribution; // JSON

    @Column(name = "compliance_metrics")
    private String complianceMetrics; // JSON

    @Column(name = "regulatory_ratios")
    private String regulatoryRatios; // JSON

    @Column(name = "audit_trail")
    private String auditTrail; // JSON

    @Column(name = "generated_by")
    private String generatedBy;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "submitted_by")
    private String submittedBy;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_format")
    private String fileFormat; // PDF, EXCEL, CSV, XML

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "is_automated", nullable = false)
    private Boolean isAutomated = false;

    @Column(name = "next_generation_date")
    private LocalDate nextGenerationDate;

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
