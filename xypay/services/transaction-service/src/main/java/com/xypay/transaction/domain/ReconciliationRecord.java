package com.xypay.transaction.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "reconciliation_records", indexes = {
    @Index(name = "idx_reconciliation_transaction", columnList = "transaction_id"),
    @Index(name = "idx_reconciliation_status", columnList = "status"),
    @Index(name = "idx_reconciliation_date", columnList = "reconciliation_date"),
    @Index(name = "idx_reconciliation_reference", columnList = "reconciliation_reference")
})
@EqualsAndHashCode(exclude = {"createdAt", "updatedAt"})
@ToString(exclude = {"createdAt", "updatedAt"})
public class ReconciliationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transaction_id", nullable = false)
    private UUID transactionId;

    @Column(name = "reconciliation_reference", nullable = false, length = 100)
    private String reconciliationReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReconciliationStatus status = ReconciliationStatus.PENDING;

    @Column(name = "external_reference", length = 100)
    private String externalReference;

    @Column(name = "external_system", length = 50)
    private String externalSystem;

    @Column(name = "amount", precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency_code", length = 3)
    private String currencyCode;

    @Column(name = "reconciliation_date")
    private LocalDateTime reconciliationDate;

    @Column(name = "value_date")
    private LocalDateTime valueDate;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "variance_amount", precision = 19, scale = 4)
    private BigDecimal varianceAmount;

    @Column(name = "variance_reason", length = 200)
    private String varianceReason;

    @Column(name = "gl_account_code", length = 20)
    private String glAccountCode;

    @Column(name = "gl_posting_status", length = 20)
    private String glPostingStatus;

    @Column(name = "gl_posting_date")
    private LocalDateTime glPostingDate;

    @Column(name = "reconciled_by", length = 100)
    private String reconciledBy;

    @Column(name = "approved_by", length = 100)
    private String approvedBy;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

