package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "customer_lifecycle_events",
    indexes = {
        @Index(name = "idx_lifecycle_customer", columnList = "customer_id"),
        @Index(name = "idx_lifecycle_corporate", columnList = "corporate_customer_id"),
        @Index(name = "idx_lifecycle_event_type", columnList = "event_type"),
        @Index(name = "idx_lifecycle_timestamp", columnList = "event_timestamp")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CustomerLifecycleEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corporate_customer_id")
    private CorporateCustomer corporateCustomer;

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

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum EventType {
        // Registration and Onboarding
        CUSTOMER_REGISTERED,
        CUSTOMER_ACTIVATED,
        CUSTOMER_DEACTIVATED,
        
        // KYC Events
        KYC_INITIATED,
        KYC_DOCUMENTS_SUBMITTED,
        KYC_VERIFICATION_STARTED,
        KYC_VERIFIED,
        KYC_REJECTED,
        KYC_EXPIRED,
        KYC_TIER_UPGRADED,
        KYC_TIER_DOWNGRADED,
        
        // Authentication Events
        LOGIN_SUCCESSFUL,
        LOGIN_FAILED,
        PASSWORD_CHANGED,
        TWO_FACTOR_ENABLED,
        TWO_FACTOR_DISABLED,
        ACCOUNT_LOCKED,
        ACCOUNT_UNLOCKED,
        
        // Status Changes
        STATUS_CHANGED,
        SUSPENDED,
        UNSUSPENDED,
        CLOSED,
        
        // Corporate Events
        CORPORATE_REGISTERED,
        SIGNATORY_ADDED,
        SIGNATORY_REMOVED,
        SIGNATORY_UPDATED,
        AUTHORITY_CHANGED,
        
        // Compliance Events
        RISK_RATING_CHANGED,
        COMPLIANCE_REVIEW_STARTED,
        COMPLIANCE_REVIEW_COMPLETED,
        SANCTIONS_CHECK_PERFORMED,
        
        // Communication Events
        NOTIFICATION_SENT,
        EMAIL_VERIFIED,
        PHONE_VERIFIED,
        
        // System Events
        DATA_UPDATED,
        PROFILE_COMPLETED,
        DOCUMENT_EXPIRED,
        RENEWAL_REQUIRED
    }
}
