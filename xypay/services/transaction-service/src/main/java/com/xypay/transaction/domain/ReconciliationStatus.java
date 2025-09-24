package com.xypay.transaction.domain;

public enum ReconciliationStatus {
    PENDING("Pending"),
    MATCHED("Matched"),
    UNMATCHED("Unmatched"),
    PARTIALLY_MATCHED("Partially Matched"),
    DISPUTED("Disputed"),
    RESOLVED("Resolved"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    private final String description;

    ReconciliationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}


