package com.xypay.analytics.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "analytics_reports")
public class AnalyticsReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "report_type", nullable = false)
    private String reportType; // TRANSACTION, CUSTOMER, ACCOUNT, FINANCIAL

    @Column(name = "from_date")
    private LocalDate fromDate;

    @Column(name = "to_date")
    private LocalDate toDate;

    @Column(name = "format")
    private String format; // JSON, CSV, PDF

    @Column(name = "group_by")
    private String groupBy; // DAILY, WEEKLY, MONTHLY

    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, GENERATING, COMPLETED, FAILED

    @Column(name = "data", columnDefinition = "TEXT")
    private String data;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "error_message")
    private String errorMessage;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
