package com.xypay.transaction.domain;

/**
 * Enumeration of transaction types supported by the system
 */
public enum TransactionType {
    // Basic transaction types
    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    
    // Transfer types
    INTERNAL_TRANSFER("Internal Transfer"),
    EXTERNAL_TRANSFER("External Transfer"),
    TRANSFER_DEBIT("Transfer Debit"),
    TRANSFER_CREDIT("Transfer Credit"),
    
    // Payment types
    PAYMENT("Payment"),
    BILL_PAYMENT("Bill Payment"),
    MOBILE_PAYMENT("Mobile Payment"),
    CARD_PAYMENT("Card Payment"),
    
    // Standing instructions
    STANDING_INSTRUCTION("Standing Instruction"),
    RECURRING_PAYMENT("Recurring Payment"),
    SCHEDULED_PAYMENT("Scheduled Payment"),
    
    // External system transactions
    SWIFT_TRANSFER("SWIFT Transfer"),
    ISO_20022_TRANSFER("ISO 20022 Transfer"),
    ACH_TRANSFER("ACH Transfer"),
    WIRE_TRANSFER("Wire Transfer"),
    
    // Fee and adjustment types
    FEE("Fee"),
    INTEREST("Interest"),
    ADJUSTMENT("Adjustment"),
    REVERSAL("Reversal"),
    REFUND("Refund"),
    
    // Loan related
    LOAN_DISBURSEMENT("Loan Disbursement"),
    LOAN_REPAYMENT("Loan Repayment"),
    LOAN_INTEREST("Loan Interest"),
    
    // Investment related
    INVESTMENT("Investment"),
    DIVIDEND("Dividend"),
    CAPITAL_GAIN("Capital Gain"),
    
    // System transactions
    SYSTEM_ADJUSTMENT("System Adjustment"),
    RECONCILIATION("Reconciliation"),
    GL_POSTING("GL Posting"),
    
    // Other
    OTHER("Other");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if this is a debit transaction type
     */
    public boolean isDebit() {
        return this == WITHDRAWAL || 
               this == TRANSFER_DEBIT || 
               this == PAYMENT || 
               this == BILL_PAYMENT || 
               this == MOBILE_PAYMENT || 
               this == CARD_PAYMENT ||
               this == FEE ||
               this == LOAN_REPAYMENT ||
               this == INVESTMENT ||
               this == REVERSAL;
    }

    /**
     * Check if this is a credit transaction type
     */
    public boolean isCredit() {
        return this == DEPOSIT || 
               this == TRANSFER_CREDIT || 
               this == INTEREST || 
               this == REFUND ||
               this == LOAN_DISBURSEMENT ||
               this == DIVIDEND ||
               this == CAPITAL_GAIN;
    }

    /**
     * Check if this is a transfer transaction type
     */
    public boolean isTransfer() {
        return this == INTERNAL_TRANSFER || 
               this == EXTERNAL_TRANSFER || 
               this == TRANSFER_DEBIT || 
               this == TRANSFER_CREDIT ||
               this == SWIFT_TRANSFER ||
               this == ISO_20022_TRANSFER ||
               this == ACH_TRANSFER ||
               this == WIRE_TRANSFER;
    }

    /**
     * Check if this is a standing instruction transaction type
     */
    public boolean isStandingInstruction() {
        return this == STANDING_INSTRUCTION || 
               this == RECURRING_PAYMENT || 
               this == SCHEDULED_PAYMENT;
    }

    /**
     * Check if this is an external system transaction type
     */
    public boolean isExternalSystem() {
        return this == SWIFT_TRANSFER || 
               this == ISO_20022_TRANSFER || 
               this == ACH_TRANSFER || 
               this == WIRE_TRANSFER;
    }
}
