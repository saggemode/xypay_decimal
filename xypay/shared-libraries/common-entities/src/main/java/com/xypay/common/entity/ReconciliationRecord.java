package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "reconciliation_records",
    indexes = {
        @Index(name = "idx_recon_account", columnList = "account_id"),
        @Index(name = "idx_recon_date", columnList = "reconciliation_date"),
        @Index(name = "idx_recon_status", columnList = "status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ReconciliationRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "reconciliation_date", nullable = false)
    private LocalDateTime reconciliationDate;

    @Column(name = "statement_balance", precision = 19, scale = 4, nullable = false)
    private BigDecimal statementBalance;

    @Column(name = "system_balance", precision = 19, scale = 4, nullable = false)
    private BigDecimal systemBalance;

    @Column(name = "difference", precision = 19, scale = 4, nullable = false)
    private BigDecimal difference;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private Status status = Status.PENDING;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "reconciled_by", length = 50)
    private String reconciledBy;

    @Column(name = "reconciled_at")
    private LocalDateTime reconciledAt;

    public enum Status {
        PENDING, COMPLETED, DISCREPANCY
    }
}