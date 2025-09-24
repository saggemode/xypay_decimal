package com.xypay.transaction.domain;

public enum StandingInstructionStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    EXPIRED("Expired"),
    CANCELLED("Cancelled");

    private final String description;

    StandingInstructionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}