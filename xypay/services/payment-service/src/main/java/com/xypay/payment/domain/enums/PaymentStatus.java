package com.xypay.payment.domain.enums;

/**
 * Enumeration for different payment statuses throughout the payment lifecycle
 */
public enum PaymentStatus {
    
    // Initial States
    PENDING("Pending", "Payment is pending processing", false, false),
    INITIATED("Initiated", "Payment has been initiated", false, false),
    CREATED("Created", "Payment record has been created", false, false),
    SUBMITTED("Submitted", "Payment has been submitted for processing", false, false),
    
    // Processing States
    PROCESSING("Processing", "Payment is being processed", false, false),
    VALIDATING("Validating", "Payment is being validated", false, false),
    AUTHORIZING("Authorizing", "Payment is being authorized", false, false),
    AUTHENTICATING("Authenticating", "Payment is being authenticated", false, false),
    VERIFYING("Verifying", "Payment details are being verified", false, false),
    CHECKING("Checking", "Payment is being checked", false, false),
    REVIEWING("Reviewing", "Payment is under review", false, false),
    APPROVING("Approving", "Payment is being approved", false, false),
    
    // Success States
    COMPLETED("Completed", "Payment has been completed successfully", true, true),
    SUCCESSFUL("Successful", "Payment was successful", true, true),
    APPROVED("Approved", "Payment has been approved", true, true),
    CONFIRMED("Confirmed", "Payment has been confirmed", true, true),
    SETTLED("Settled", "Payment has been settled", true, true),
    FINALIZED("Finalized", "Payment has been finalized", true, true),
    DELIVERED("Delivered", "Payment has been delivered", true, true),
    RECEIVED("Received", "Payment has been received", true, true),
    
    // Failure States
    FAILED("Failed", "Payment has failed", true, false),
    REJECTED("Rejected", "Payment has been rejected", true, false),
    DECLINED("Declined", "Payment has been declined", true, false),
    DENIED("Denied", "Payment has been denied", true, false),
    INVALID("Invalid", "Payment is invalid", true, false),
    EXPIRED("Expired", "Payment has expired", true, false),
    TIMEOUT("Timeout", "Payment has timed out", true, false),
    CANCELLED("Cancelled", "Payment has been cancelled", true, false),
    ABORTED("Aborted", "Payment has been aborted", true, false),
    TERMINATED("Terminated", "Payment has been terminated", true, false),
    SUSPENDED("Suspended", "Payment has been suspended", true, false),
    BLOCKED("Blocked", "Payment has been blocked", true, false),
    FROZEN("Frozen", "Payment has been frozen", true, false),
    HOLD("Hold", "Payment is on hold", true, false),
    QUARANTINE("Quarantine", "Payment is in quarantine", true, false),
    
    // Error States
    ERROR("Error", "Payment encountered an error", true, false),
    EXCEPTION("Exception", "Payment encountered an exception", true, false),
    SYSTEM_ERROR("System Error", "Payment encountered a system error", true, false),
    NETWORK_ERROR("Network Error", "Payment encountered a network error", true, false),
    GATEWAY_ERROR("Gateway Error", "Payment encountered a gateway error", true, false),
    PROCESSING_ERROR("Processing Error", "Payment encountered a processing error", true, false),
    VALIDATION_ERROR("Validation Error", "Payment encountered a validation error", true, false),
    AUTHORIZATION_ERROR("Authorization Error", "Payment encountered an authorization error", true, false),
    AUTHENTICATION_ERROR("Authentication Error", "Payment encountered an authentication error", true, false),
    VERIFICATION_ERROR("Verification Error", "Payment encountered a verification error", true, false),
    CONFIGURATION_ERROR("Configuration Error", "Payment encountered a configuration error", true, false),
    INTEGRATION_ERROR("Integration Error", "Payment encountered an integration error", true, false),
    EXTERNAL_ERROR("External Error", "Payment encountered an external service error", true, false),
    INTERNAL_ERROR("Internal Error", "Payment encountered an internal error", true, false),
    UNKNOWN_ERROR("Unknown Error", "Payment encountered an unknown error", true, false),
    
    // Fraud and Security States
    FRAUD_DETECTED("Fraud Detected", "Fraud has been detected in the payment", true, false),
    SUSPICIOUS("Suspicious", "Payment is suspicious", true, false),
    HIGH_RISK("High Risk", "Payment is high risk", true, false),
    MEDIUM_RISK("Medium Risk", "Payment is medium risk", false, false),
    LOW_RISK("Low Risk", "Payment is low risk", false, false),
    SECURITY_CHECK("Security Check", "Payment is under security check", false, false),
    MANUAL_REVIEW("Manual Review", "Payment requires manual review", false, false),
    COMPLIANCE_CHECK("Compliance Check", "Payment is under compliance check", false, false),
    AML_CHECK("AML Check", "Payment is under AML check", false, false),
    KYC_CHECK("KYC Check", "Payment is under KYC check", false, false),
    SANCTIONS_CHECK("Sanctions Check", "Payment is under sanctions check", false, false),
    
    // Dispute and Chargeback States
    DISPUTED("Disputed", "Payment is disputed", true, false),
    CHARGEBACK("Chargeback", "Payment has been charged back", true, false),
    REVERSED("Reversed", "Payment has been reversed", true, false),
    REFUNDED("Refunded", "Payment has been refunded", true, false),
    PARTIALLY_REFUNDED("Partially Refunded", "Payment has been partially refunded", true, false),
    REFUND_PENDING("Refund Pending", "Refund is pending", false, false),
    REFUND_PROCESSING("Refund Processing", "Refund is being processed", false, false),
    REFUND_COMPLETED("Refund Completed", "Refund has been completed", true, true),
    REFUND_FAILED("Refund Failed", "Refund has failed", true, false),
    
    // Retry States
    RETRY("Retry", "Payment is being retried", false, false),
    RETRYING("Retrying", "Payment is being retried", false, false),
    MAX_RETRIES_EXCEEDED("Max Retries Exceeded", "Maximum retry attempts exceeded", true, false),
    
    // Webhook States
    WEBHOOK_PENDING("Webhook Pending", "Webhook notification is pending", false, false),
    WEBHOOK_SENT("Webhook Sent", "Webhook notification has been sent", false, false),
    WEBHOOK_DELIVERED("Webhook Delivered", "Webhook notification has been delivered", false, false),
    WEBHOOK_FAILED("Webhook Failed", "Webhook notification has failed", false, false),
    WEBHOOK_RETRY("Webhook Retry", "Webhook notification is being retried", false, false),
    
    // Settlement States
    SETTLEMENT_PENDING("Settlement Pending", "Settlement is pending", false, false),
    SETTLEMENT_PROCESSING("Settlement Processing", "Settlement is being processed", false, false),
    SETTLEMENT_COMPLETED("Settlement Completed", "Settlement has been completed", true, true),
    SETTLEMENT_FAILED("Settlement Failed", "Settlement has failed", true, false),
    
    // Reconciliation States
    RECONCILIATION_PENDING("Reconciliation Pending", "Reconciliation is pending", false, false),
    RECONCILIATION_PROCESSING("Reconciliation Processing", "Reconciliation is being processed", false, false),
    RECONCILIATION_COMPLETED("Reconciliation Completed", "Reconciliation has been completed", true, true),
    RECONCILIATION_FAILED("Reconciliation Failed", "Reconciliation has failed", true, false),
    RECONCILIATION_MISMATCH("Reconciliation Mismatch", "Reconciliation has a mismatch", true, false),
    
    // Audit States
    AUDIT_PENDING("Audit Pending", "Audit is pending", false, false),
    AUDIT_PROCESSING("Audit Processing", "Audit is being processed", false, false),
    AUDIT_COMPLETED("Audit Completed", "Audit has been completed", true, true),
    AUDIT_FAILED("Audit Failed", "Audit has failed", true, false),
    
    // Archive States
    ARCHIVED("Archived", "Payment has been archived", true, true),
    DELETED("Deleted", "Payment has been deleted", true, false),
    PURGED("Purged", "Payment has been purged", true, false);
    
    private final String displayName;
    private final String description;
    private final boolean isFinal;
    private final boolean isSuccess;
    
    PaymentStatus(String displayName, String description, boolean isFinal, boolean isSuccess) {
        this.displayName = displayName;
        this.description = description;
        this.isFinal = isFinal;
        this.isSuccess = isSuccess;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this is a final status (no further processing expected)
     */
    public boolean isFinal() {
        return isFinal;
    }
    
    /**
     * Check if this is a success status
     */
    public boolean isSuccess() {
        return isSuccess;
    }
    
    /**
     * Check if this is a failure status
     */
    public boolean isFailure() {
        return isFinal && !isSuccess;
    }
    
    /**
     * Check if this is a pending status (still being processed)
     */
    public boolean isPending() {
        return !isFinal;
    }
    
    /**
     * Check if this is an error status
     */
    public boolean isError() {
        return this == ERROR || this == EXCEPTION || this == SYSTEM_ERROR || 
               this == NETWORK_ERROR || this == GATEWAY_ERROR || this == PROCESSING_ERROR ||
               this == VALIDATION_ERROR || this == AUTHORIZATION_ERROR || this == AUTHENTICATION_ERROR ||
               this == VERIFICATION_ERROR || this == CONFIGURATION_ERROR || this == INTEGRATION_ERROR ||
               this == EXTERNAL_ERROR || this == INTERNAL_ERROR || this == UNKNOWN_ERROR;
    }
    
    /**
     * Check if this is a fraud-related status
     */
    public boolean isFraudRelated() {
        return this == FRAUD_DETECTED || this == SUSPICIOUS || this == HIGH_RISK || 
               this == MEDIUM_RISK || this == LOW_RISK || this == SECURITY_CHECK ||
               this == MANUAL_REVIEW || this == COMPLIANCE_CHECK || this == AML_CHECK ||
               this == KYC_CHECK || this == SANCTIONS_CHECK;
    }
    
    /**
     * Check if this is a dispute-related status
     */
    public boolean isDisputeRelated() {
        return this == DISPUTED || this == CHARGEBACK || this == REVERSED || 
               this == REFUNDED || this == PARTIALLY_REFUNDED || this == REFUND_PENDING ||
               this == REFUND_PROCESSING || this == REFUND_COMPLETED || this == REFUND_FAILED;
    }
    
    /**
     * Check if this is a retry-related status
     */
    public boolean isRetryRelated() {
        return this == RETRY || this == RETRYING || this == MAX_RETRIES_EXCEEDED;
    }
    
    /**
     * Check if this is a webhook-related status
     */
    public boolean isWebhookRelated() {
        return this == WEBHOOK_PENDING || this == WEBHOOK_SENT || this == WEBHOOK_DELIVERED ||
               this == WEBHOOK_FAILED || this == WEBHOOK_RETRY;
    }
    
    /**
     * Check if this is a settlement-related status
     */
    public boolean isSettlementRelated() {
        return this == SETTLEMENT_PENDING || this == SETTLEMENT_PROCESSING || 
               this == SETTLEMENT_COMPLETED || this == SETTLEMENT_FAILED;
    }
    
    /**
     * Check if this is a reconciliation-related status
     */
    public boolean isReconciliationRelated() {
        return this == RECONCILIATION_PENDING || this == RECONCILIATION_PROCESSING ||
               this == RECONCILIATION_COMPLETED || this == RECONCILIATION_FAILED ||
               this == RECONCILIATION_MISMATCH;
    }
    
    /**
     * Check if this is an audit-related status
     */
    public boolean isAuditRelated() {
        return this == AUDIT_PENDING || this == AUDIT_PROCESSING ||
               this == AUDIT_COMPLETED || this == AUDIT_FAILED;
    }
    
    /**
     * Check if this is an archive-related status
     */
    public boolean isArchiveRelated() {
        return this == ARCHIVED || this == DELETED || this == PURGED;
    }
    
    /**
     * Get all final statuses
     */
    public static PaymentStatus[] getFinalStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isFinal)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all success statuses
     */
    public static PaymentStatus[] getSuccessStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isSuccess)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all failure statuses
     */
    public static PaymentStatus[] getFailureStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isFailure)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all pending statuses
     */
    public static PaymentStatus[] getPendingStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isPending)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all error statuses
     */
    public static PaymentStatus[] getErrorStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isError)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all fraud-related statuses
     */
    public static PaymentStatus[] getFraudRelatedStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isFraudRelated)
                .toArray(PaymentStatus[]::new);
    }
    
    /**
     * Get all dispute-related statuses
     */
    public static PaymentStatus[] getDisputeRelatedStatuses() {
        return java.util.Arrays.stream(values())
                .filter(PaymentStatus::isDisputeRelated)
                .toArray(PaymentStatus[]::new);
    }
}
