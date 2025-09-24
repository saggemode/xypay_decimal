package com.xypay.compliance.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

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

    @Column(name = "report_reference", unique = true, nullable = false)
    private String reportReference;

    @Column(name = "report_type", nullable = false)
    private String reportType; // BASEL_III, IFRS_9, AML, FRAUD, REGULATORY

    @Column(name = "report_name", nullable = false)
    private String reportName;

    @Column(name = "reporting_period_start", nullable = false)
    private LocalDate reportingPeriodStart;

    @Column(name = "reporting_period_end", nullable = false)
    private LocalDate reportingPeriodEnd;

    @Column(name = "status", nullable = false)
    private String status = "DRAFT"; // DRAFT, GENERATING, COMPLETED, SUBMITTED, APPROVED

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_format")
    private String fileFormat; // PDF, EXCEL, CSV, XML

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "generated_by")
    private UUID generatedBy;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "submitted_to")
    private String submittedTo; // Regulatory body

    @Column(name = "submission_date")
    private LocalDateTime submissionDate;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "report_data")
    private String reportData; // JSON data

    @Column(name = "summary")
    private String summary;

    @Column(name = "notes")
    private String notes;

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
