package com.xypay.transaction.domain;

public enum StandingInstructionFrequency {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    QUARTERLY("Quarterly"),
    YEARLY("Yearly"),
    CUSTOM("Custom");

    private final String description;

    StandingInstructionFrequency(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}