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
@Table(name = "account_limits",
    indexes = {
        @Index(name = "idx_limit_account", columnList = "account_id"),
        @Index(name = "idx_limit_type", columnList = "limit_type"),
        @Index(name = "idx_limit_status", columnList = "status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountLimit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "limit_type", length = 50, nullable = false)
    private LimitType limitType;

    @Column(name = "limit_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal limitAmount;

    @Column(name = "used_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal usedAmount = BigDecimal.ZERO;

    @Column(name = "available_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal availableAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private LimitStatus status = LimitStatus.ACTIVE;

    @Column(name = "effective_date", nullable = false)
    private LocalDateTime effectiveDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "reset_frequency", length = 20)
    private String resetFrequency; // DAILY, WEEKLY, MONTHLY, YEARLY, NEVER

    @Column(name = "last_reset_date")
    private LocalDateTime lastResetDate;

    @Column(name = "next_reset_date")
    private LocalDateTime nextResetDate;

    @Column(name = "auto_reset_enabled")
    private Boolean autoResetEnabled = true;

    @Column(name = "alert_threshold_percentage", precision = 5, scale = 2)
    private BigDecimal alertThresholdPercentage; // Alert when 80% of limit is used

    @Column(name = "alert_sent")
    private Boolean alertSent = false;

    @Column(name = "last_alert_sent")
    private LocalDateTime lastAlertSent;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "NGN";

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum LimitType {
        DAILY_TRANSACTION_LIMIT,
        MONTHLY_TRANSACTION_LIMIT,
        YEARLY_TRANSACTION_LIMIT,
        DAILY_WITHDRAWAL_LIMIT,
        MONTHLY_WITHDRAWAL_LIMIT,
        DAILY_DEPOSIT_LIMIT,
        MONTHLY_DEPOSIT_LIMIT,
        MAXIMUM_BALANCE_LIMIT,
        MINIMUM_BALANCE_LIMIT,
        OVERDRAFT_LIMIT,
        CREDIT_LIMIT,
        TRANSFER_LIMIT,
        ATM_LIMIT,
        ONLINE_TRANSACTION_LIMIT,
        MOBILE_TRANSACTION_LIMIT,
        INTERNATIONAL_TRANSACTION_LIMIT
    }

    public enum LimitStatus {
        ACTIVE, INACTIVE, SUSPENDED, EXPIRED, EXCEEDED
    }

    // Convenience methods for compatibility
    public UUID getAccountId() {
        return account != null ? account.getId() : null;
    }

    public BigDecimal getCurrentUsage() {
        return usedAmount;
    }
}
