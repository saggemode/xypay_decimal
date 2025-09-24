package com.xypay.payment.domain.enums;

/**
 * Enumeration for different types of payments supported by the system
 */
public enum PaymentType {
    
    // Card Payments
    VISA("Visa Card Payment", "CARD"),
    MASTERCARD("Mastercard Payment", "CARD"),
    AMERICAN_EXPRESS("American Express Payment", "CARD"),
    DISCOVER("Discover Card Payment", "CARD"),
    JCB("JCB Card Payment", "CARD"),
    DINERS_CLUB("Diners Club Payment", "CARD"),
    
    // Mobile Money Payments
    MTN_MOBILE_MONEY("MTN Mobile Money", "MOBILE_MONEY"),
    AIRTEL_MONEY("Airtel Money", "MOBILE_MONEY"),
    ORANGE_MONEY("Orange Money", "MOBILE_MONEY"),
    VODAFONE_CASH("Vodafone Cash", "MOBILE_MONEY"),
    SAFARICOM_MPESA("Safaricom M-Pesa", "MOBILE_MONEY"),
    TIGO_PESA("Tigo Pesa", "MOBILE_MONEY"),
    
    // Bank Transfers
    BANK_TRANSFER("Bank Transfer", "BANK_TRANSFER"),
    ACH_TRANSFER("ACH Transfer", "BANK_TRANSFER"),
    WIRE_TRANSFER("Wire Transfer", "BANK_TRANSFER"),
    SEPA_TRANSFER("SEPA Transfer", "BANK_TRANSFER"),
    
    // Digital Wallets
    PAYPAL("PayPal", "DIGITAL_WALLET"),
    APPLE_PAY("Apple Pay", "DIGITAL_WALLET"),
    GOOGLE_PAY("Google Pay", "DIGITAL_WALLET"),
    SAMSUNG_PAY("Samsung Pay", "DIGITAL_WALLET"),
    AMAZON_PAY("Amazon Pay", "DIGITAL_WALLET"),
    
    // QR Code Payments
    QR_PAYMENT("QR Code Payment", "QR_PAYMENT"),
    WECHAT_PAY("WeChat Pay", "QR_PAYMENT"),
    ALIPAY("Alipay", "QR_PAYMENT"),
    
    // Bill Payments
    ELECTRICITY_BILL("Electricity Bill", "BILL_PAYMENT"),
    WATER_BILL("Water Bill", "BILL_PAYMENT"),
    INTERNET_BILL("Internet Bill", "BILL_PAYMENT"),
    PHONE_BILL("Phone Bill", "BILL_PAYMENT"),
    CABLE_BILL("Cable TV Bill", "BILL_PAYMENT"),
    INSURANCE_PREMIUM("Insurance Premium", "BILL_PAYMENT"),
    LOAN_REPAYMENT("Loan Repayment", "BILL_PAYMENT"),
    TAX_PAYMENT("Tax Payment", "BILL_PAYMENT"),
    
    // Cryptocurrency
    BITCOIN("Bitcoin", "CRYPTOCURRENCY"),
    ETHEREUM("Ethereum", "CRYPTOCURRENCY"),
    LITECOIN("Litecoin", "CRYPTOCURRENCY"),
    RIPPLE("Ripple", "CRYPTOCURRENCY"),
    
    // Cash Payments
    CASH_DEPOSIT("Cash Deposit", "CASH"),
    CASH_WITHDRAWAL("Cash Withdrawal", "CASH"),
    
    // Other
    REFUND("Refund", "REFUND"),
    REVERSAL("Reversal", "REVERSAL"),
    CHARGEBACK("Chargeback", "CHARGEBACK"),
    DISPUTE("Dispute", "DISPUTE"),
    SETTLEMENT("Settlement", "SETTLEMENT"),
    COMMISSION("Commission", "COMMISSION"),
    FEE("Fee", "FEE"),
    BONUS("Bonus", "BONUS"),
    REWARD("Reward", "REWARD"),
    CASHBACK("Cashback", "CASHBACK"),
    DISCOUNT("Discount", "DISCOUNT"),
    CREDIT("Credit", "CREDIT"),
    DEBIT("Debit", "DEBIT"),
    TRANSFER("Transfer", "TRANSFER"),
    EXCHANGE("Currency Exchange", "EXCHANGE"),
    INVESTMENT("Investment", "INVESTMENT"),
    LOAN("Loan", "LOAN"),
    SAVINGS("Savings", "SAVINGS"),
    PENSION("Pension", "PENSION"),
    INSURANCE("Insurance", "INSURANCE"),
    GAMBLING("Gambling", "GAMBLING"),
    GAMING("Gaming", "GAMING"),
    ENTERTAINMENT("Entertainment", "ENTERTAINMENT"),
    TRAVEL("Travel", "TRAVEL"),
    HOTEL("Hotel", "HOTEL"),
    RESTAURANT("Restaurant", "RESTAURANT"),
    GROCERY("Grocery", "GROCERY"),
    SHOPPING("Shopping", "SHOPPING"),
    HEALTHCARE("Healthcare", "HEALTHCARE"),
    EDUCATION("Education", "EDUCATION"),
    TRANSPORT("Transport", "TRANSPORT"),
    FUEL("Fuel", "FUEL"),
    UTILITIES("Utilities", "UTILITIES"),
    SUBSCRIPTION("Subscription", "SUBSCRIPTION"),
    DONATION("Donation", "DONATION"),
    CHARITY("Charity", "CHARITY"),
    GIFT("Gift", "GIFT"),
    RENT("Rent", "RENT"),
    SALARY("Salary", "SALARY"),
    WAGE("Wage", "WAGE"),
    PENSION_PAYMENT("Pension Payment", "PENSION_PAYMENT"),
    BENEFIT("Benefit", "BENEFIT"),
    GRANT("Grant", "GRANT"),
    SCHOLARSHIP("Scholarship", "SCHOLARSHIP"),
    COMPENSATION("Compensation", "COMPENSATION"),
    REIMBURSEMENT("Reimbursement", "REIMBURSEMENT"),
    REFUND_PROCESSING("Refund Processing", "REFUND_PROCESSING"),
    CHARGEBACK_PROCESSING("Chargeback Processing", "CHARGEBACK_PROCESSING"),
    DISPUTE_RESOLUTION("Dispute Resolution", "DISPUTE_RESOLUTION"),
    FRAUD_PREVENTION("Fraud Prevention", "FRAUD_PREVENTION"),
    COMPLIANCE("Compliance", "COMPLIANCE"),
    AUDIT("Audit", "AUDIT"),
    RECONCILIATION("Reconciliation", "RECONCILIATION"),
    SETTLEMENT_PROCESSING("Settlement Processing", "SETTLEMENT_PROCESSING"),
    CURRENCY_CONVERSION("Currency Conversion", "CURRENCY_CONVERSION"),
    INTEREST_PAYMENT("Interest Payment", "INTEREST_PAYMENT"),
    DIVIDEND("Dividend", "DIVIDEND"),
    CAPITAL_GAIN("Capital Gain", "CAPITAL_GAIN"),
    CAPITAL_LOSS("Capital Loss", "CAPITAL_LOSS"),
    DEPRECIATION("Depreciation", "DEPRECIATION"),
    AMORTIZATION("Amortization", "AMORTIZATION"),
    PROVISION("Provision", "PROVISION"),
    RESERVE("Reserve", "RESERVE"),
    CONTINGENCY("Contingency", "CONTINGENCY"),
    EMERGENCY("Emergency", "EMERGENCY"),
    MAINTENANCE("Maintenance", "MAINTENANCE"),
    REPAIR("Repair", "REPAIR"),
    UPGRADE("Upgrade", "UPGRADE"),
    RENEWAL("Renewal", "RENEWAL"),
    EXTENSION("Extension", "EXTENSION"),
    TERMINATION("Termination", "TERMINATION"),
    CANCELLATION("Cancellation", "CANCELLATION"),
    SUSPENSION("Suspension", "SUSPENSION"),
    REACTIVATION("Reactivation", "REACTIVATION"),
    ACTIVATION("Activation", "ACTIVATION"),
    DEACTIVATION("Deactivation", "DEACTIVATION"),
    REGISTRATION("Registration", "REGISTRATION"),
    VERIFICATION("Verification", "VERIFICATION"),
    VALIDATION("Validation", "VALIDATION"),
    AUTHENTICATION("Authentication", "AUTHENTICATION"),
    AUTHORIZATION("Authorization", "AUTHORIZATION"),
    APPROVAL("Approval", "APPROVAL"),
    REJECTION("Rejection", "REJECTION"),
    PENDING("Pending", "PENDING"),
    PROCESSING("Processing", "PROCESSING"),
    COMPLETED("Completed", "COMPLETED"),
    FAILED("Failed", "FAILED"),
    CANCELLED("Cancelled", "CANCELLED"),
    EXPIRED("Expired", "EXPIRED"),
    TIMEOUT("Timeout", "TIMEOUT"),
    ERROR("Error", "ERROR"),
    UNKNOWN("Unknown", "UNKNOWN");
    
    private final String description;
    private final String category;
    
    PaymentType(String description, String category) {
        this.description = description;
        this.category = category;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getCategory() {
        return category;
    }
    
    /**
     * Check if this payment type belongs to a specific category
     */
    public boolean isCategory(String category) {
        return this.category.equalsIgnoreCase(category);
    }
    
    /**
     * Check if this is a card payment type
     */
    public boolean isCardPayment() {
        return isCategory("CARD");
    }
    
    /**
     * Check if this is a mobile money payment type
     */
    public boolean isMobileMoneyPayment() {
        return isCategory("MOBILE_MONEY");
    }
    
    /**
     * Check if this is a bank transfer payment type
     */
    public boolean isBankTransfer() {
        return isCategory("BANK_TRANSFER");
    }
    
    /**
     * Check if this is a digital wallet payment type
     */
    public boolean isDigitalWallet() {
        return isCategory("DIGITAL_WALLET");
    }
    
    /**
     * Check if this is a QR payment type
     */
    public boolean isQRPayment() {
        return isCategory("QR_PAYMENT");
    }
    
    /**
     * Check if this is a bill payment type
     */
    public boolean isBillPayment() {
        return isCategory("BILL_PAYMENT");
    }
    
    /**
     * Check if this is a cryptocurrency payment type
     */
    public boolean isCryptocurrency() {
        return isCategory("CRYPTOCURRENCY");
    }
    
    /**
     * Check if this is a cash payment type
     */
    public boolean isCashPayment() {
        return isCategory("CASH");
    }
    
    /**
     * Get all payment types for a specific category
     */
    public static PaymentType[] getByCategory(String category) {
        return java.util.Arrays.stream(values())
                .filter(type -> type.isCategory(category))
                .toArray(PaymentType[]::new);
    }
    
    /**
     * Get all card payment types
     */
    public static PaymentType[] getCardPaymentTypes() {
        return getByCategory("CARD");
    }
    
    /**
     * Get all mobile money payment types
     */
    public static PaymentType[] getMobileMoneyPaymentTypes() {
        return getByCategory("MOBILE_MONEY");
    }
    
    /**
     * Get all digital wallet payment types
     */
    public static PaymentType[] getDigitalWalletPaymentTypes() {
        return getByCategory("DIGITAL_WALLET");
    }
    
    /**
     * Get all bill payment types
     */
    public static PaymentType[] getBillPaymentTypes() {
        return getByCategory("BILL_PAYMENT");
    }
}
