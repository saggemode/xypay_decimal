package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "account_lifecycle_events",
    indexes = {
        @Index(name = "idx_lifecycle_account", columnList = "account_id"),
        @Index(name = "idx_lifecycle_sub_account", columnList = "sub_account_id"),
        @Index(name = "idx_lifecycle_event_type", columnList = "event_type"),
        @Index(name = "idx_lifecycle_timestamp", columnList = "event_timestamp")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountLifecycleEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_account_id")
    private SubAccount subAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", length = 50, nullable = false)
    private EventType eventType;

    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;

    @Column(name = "event_description", columnDefinition = "TEXT")
    private String eventDescription;

    @Column(name = "previous_status", length = 50)
    private String previousStatus;

    @Column(name = "new_status", length = 50)
    private String newStatus;

    @Column(name = "previous_balance", precision = 19, scale = 2)
    private String previousBalance;

    @Column(name = "new_balance", precision = 19, scale = 2)
    private String newBalance;

    @Column(name = "triggered_by")
    private String triggeredBy; // User ID or system

    @Column(name = "trigger_reason", columnDefinition = "TEXT")
    private String triggerReason;

    @Column(name = "event_data", columnDefinition = "TEXT")
    private String eventData; // JSON data for additional context

    @Column(name = "is_automated")
    private Boolean isAutomated = false;

    @Column(name = "requires_approval")
    private Boolean requiresApproval = false;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "related_transaction_id")
    private String relatedTransactionId;

    @Column(name = "related_customer_id")
    private String relatedCustomerId;

    @Column(name = "branch_code", length = 10)
    private String branchCode;

    @Column(name = "channel", length = 20)
    private String channel; // ONLINE, MOBILE, ATM, BRANCH, API

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum EventType {
        // Account Creation and Opening
        ACCOUNT_CREATED,
        ACCOUNT_OPENED,
        ACCOUNT_ACTIVATED,
        ACCOUNT_APPROVED,
        
        // Account Status Changes
        ACCOUNT_SUSPENDED,
        ACCOUNT_UNSUSPENDED,
        ACCOUNT_FROZEN,
        ACCOUNT_UNFROZEN,
        ACCOUNT_DORMANT,
        ACCOUNT_REACTIVATED,
        ACCOUNT_CLOSED,
        ACCOUNT_REOPENED,
        
        // Balance Events
        BALANCE_UPDATED,
        BALANCE_HOLD_PLACED,
        BALANCE_HOLD_RELEASED,
        BALANCE_HOLD_EXPIRED,
        OVERDRAFT_GRANTED,
        OVERDRAFT_REVOKED,
        MINIMUM_BALANCE_VIOLATION,
        MINIMUM_BALANCE_RESTORED,
        
        // Limit Events
        LIMIT_SET,
        LIMIT_UPDATED,
        LIMIT_EXCEEDED,
        LIMIT_RESET,
        LIMIT_SUSPENDED,
        LIMIT_REACTIVATED,
        
        // Sub-Account Events
        SUB_ACCOUNT_CREATED,
        SUB_ACCOUNT_ACTIVATED,
        SUB_ACCOUNT_SUSPENDED,
        SUB_ACCOUNT_CLOSED,
        SUB_ACCOUNT_BALANCE_TRANSFERRED,
        
        // Interest and Fees
        INTEREST_CALCULATED,
        INTEREST_CREDITED,
        FEE_CHARGED,
        FEE_REVERSED,
        PENALTY_APPLIED,
        PENALTY_WAIVED,
        
        // Compliance and Regulatory
        COMPLIANCE_REVIEW_STARTED,
        COMPLIANCE_REVIEW_COMPLETED,
        REGULATORY_HOLD_PLACED,
        REGULATORY_HOLD_RELEASED,
        SANCTIONS_CHECK_PERFORMED,
        
        // System Events
        ACCOUNT_MIGRATED,
        ACCOUNT_MERGED,
        ACCOUNT_SPLIT,
        DATA_UPDATED,
        PROFILE_COMPLETED,
        DOCUMENT_VERIFIED,
        
        // Communication Events
        NOTIFICATION_SENT,
        STATEMENT_GENERATED,
        ALERT_TRIGGERED,
        
        // Security Events
        SECURITY_ALERT,
        FRAUD_DETECTED,
        SUSPICIOUS_ACTIVITY,
        LOGIN_ATTEMPT,
        PASSWORD_CHANGED
    }

    // Convenience methods for compatibility
    public UUID getAccountId() {
        return account != null ? account.getId() : null;
    }

    public UUID getSubAccountId() {
        return subAccount != null ? subAccount.getId() : null;
    }

    public String getDescription() {
        return eventDescription;
    }

    public String getTransactionId() {
        return relatedTransactionId;
    }

    public String getCustomerId() {
        return relatedCustomerId;
    }
}
