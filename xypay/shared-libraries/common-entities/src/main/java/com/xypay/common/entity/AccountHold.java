package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "account_holds",
    indexes = {
        @Index(name = "idx_hold_account", columnList = "account_id"),
        @Index(name = "idx_hold_type", columnList = "hold_type"),
        @Index(name = "idx_hold_status", columnList = "status"),
        @Index(name = "idx_hold_expiry", columnList = "expiry_date")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountHold extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "hold_reference", length = 50, nullable = false, unique = true)
    private String holdReference;

    @Enumerated(EnumType.STRING)
    @Column(name = "hold_type", length = 50, nullable = false)
    private HoldType holdType;

    @Column(name = "hold_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal holdAmount;

    @Column(name = "original_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal originalAmount;

    @Column(name = "remaining_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal remainingAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private HoldStatus status = HoldStatus.ACTIVE;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "NGN";

    @Column(name = "reason", length = 255, nullable = false)
    private String reason;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "placed_date", nullable = false)
    private LocalDateTime placedDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "released_date")
    private LocalDateTime releasedDate;

    @Column(name = "released_by")
    private String releasedBy;

    @Column(name = "released_reason", length = 255)
    private String releasedReason;

    @Column(name = "transaction_reference", length = 50)
    private String transactionReference;

    @Column(name = "external_reference", length = 100)
    private String externalReference;

    @Column(name = "is_automatic_release")
    private Boolean isAutomaticRelease = false;

    @Column(name = "auto_release_conditions", columnDefinition = "TEXT")
    private String autoReleaseConditions; // JSON conditions for automatic release

    @Column(name = "related_hold_id")
    private String relatedHoldId; // For linked holds

    @Column(name = "priority", length = 10)
    private String priority = "NORMAL"; // HIGH, NORMAL, LOW

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum HoldType {
        TRANSACTION_HOLD,
        AUTHORIZATION_HOLD,
        DISPUTE_HOLD,
        COMPLIANCE_HOLD,
        FRAUD_HOLD,
        REGULATORY_HOLD,
        COURT_ORDER_HOLD,
        DEATH_HOLD,
        BANKRUPTCY_HOLD,
        TAX_HOLD,
        GARNISHMENT_HOLD,
        MAINTENANCE_HOLD,
        SYSTEM_HOLD,
        MANUAL_HOLD
    }

    public enum HoldStatus {
        ACTIVE, PARTIALLY_RELEASED, RELEASED, EXPIRED, CANCELLED
    }

    // Convenience methods for compatibility
    public UUID getAccountId() {
        return account != null ? account.getId() : null;
    }

    public BigDecimal getAmount() {
        return holdAmount;
    }

    public String getPlacedBy() {
        return getCreatedBy() != null ? getCreatedBy().toString() : null; // Using createdBy as placedBy
    }
}
