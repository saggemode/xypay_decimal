package com.xypay.transaction.domain;

/**
 * Enumeration of transaction channels
 */
public enum TransactionChannel {
    MOBILE_APP("Mobile App"),
    WEB_PORTAL("Web Portal"),
    API("API"),
    ATM("ATM"),
    POS("Point of Sale"),
    BRANCH("Branch"),
    CALL_CENTER("Call Center"),
    SMS("SMS"),
    EMAIL("Email"),
    SWIFT("SWIFT"),
    ACH("ACH"),
    WIRE("Wire Transfer"),
    CARD_NETWORK("Card Network"),
    PAYMENT_GATEWAY("Payment Gateway"),
    ISO_20022("ISO 20022"),
    BATCH("Batch Processing"),
    SYSTEM("System"),
    RECONCILIATION("Reconciliation"),
    MANUAL("Manual"),
    OTHER("Other");

    private final String description;

    TransactionChannel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this is a digital channel
     */
    public boolean isDigital() {
        return this == MOBILE_APP || 
               this == WEB_PORTAL || 
               this == API || 
               this == SMS || 
               this == EMAIL;
    }

    /**
     * Check if this is a physical channel
     */
    public boolean isPhysical() {
        return this == ATM || 
               this == POS || 
               this == BRANCH || 
               this == CALL_CENTER;
    }

    /**
     * Check if this is an external system channel
     */
    public boolean isExternalSystem() {
        return this == SWIFT || 
               this == ACH || 
               this == WIRE || 
               this == CARD_NETWORK || 
               this == PAYMENT_GATEWAY || 
               this == ISO_20022;
    }

    /**
     * Check if this is a system channel
     */
    public boolean isSystem() {
        return this == BATCH || 
               this == SYSTEM || 
               this == RECONCILIATION || 
               this == MANUAL;
    }

    /**
     * Check if this channel requires real-time processing
     */
    public boolean requiresRealTime() {
        return this == MOBILE_APP || 
               this == WEB_PORTAL || 
               this == API || 
               this == ATM || 
               this == POS || 
               this == BRANCH || 
               this == CALL_CENTER;
    }

    /**
     * Check if this channel supports batch processing
     */
    public boolean supportsBatch() {
        return this == BATCH || 
               this == SYSTEM || 
               this == RECONCILIATION || 
               this == ACH || 
               this == SWIFT;
    }
}
