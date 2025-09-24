package com.xypay.transaction.domain;

/**
 * Enumeration of transaction statuses
 */
public enum TransactionStatus {
    PENDING("Pending"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    REVERSED("Reversed"),
    EXPIRED("Expired"),
    SCHEDULED("Scheduled"),
    PARTIALLY_COMPLETED("Partially Completed"),
    REQUIRES_APPROVAL("Requires Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    SUSPENDED("Suspended"),
    RECONCILED("Reconciled"),
    UNRECONCILED("Unreconciled"),
    GL_POSTED("GL Posted"),
    GL_PENDING("GL Pending"),
    GL_FAILED("GL Failed");

    private final String description;

    TransactionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this is a final status (no further processing expected)
     */
    public boolean isFinal() {
        return this == COMPLETED || 
               this == FAILED || 
               this == CANCELLED || 
               this == REVERSED || 
               this == EXPIRED ||
               this == REJECTED;
    }

    /**
     * Check if this is a successful status
     */
    public boolean isSuccessful() {
        return this == COMPLETED || 
               this == RECONCILED || 
               this == GL_POSTED;
    }

    /**
     * Check if this is a failed status
     */
    public boolean isFailed() {
        return this == FAILED || 
               this == CANCELLED || 
               this == EXPIRED || 
               this == REJECTED ||
               this == GL_FAILED;
    }

    /**
     * Check if this status allows reversal
     */
    public boolean allowsReversal() {
        return this == COMPLETED || 
               this == RECONCILED || 
               this == GL_POSTED;
    }

    /**
     * Check if this status allows retry
     */
    public boolean allowsRetry() {
        return this == FAILED || 
               this == SUSPENDED || 
               this == GL_FAILED;
    }

    /**
     * Check if this is a processing status
     */
    public boolean isProcessing() {
        return this == PENDING || 
               this == PROCESSING || 
               this == SCHEDULED || 
               this == REQUIRES_APPROVAL || 
               this == APPROVED ||
               this == GL_PENDING;
    }
}
