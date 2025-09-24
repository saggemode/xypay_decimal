package com.xypay.payment.domain.enums;

/**
 * Enumeration for different payment methods supported by the system
 */
public enum PaymentMethod {
    
    // Credit Cards
    VISA_CREDIT("Visa Credit Card", "CARD", "CREDIT"),
    MASTERCARD_CREDIT("Mastercard Credit Card", "CARD", "CREDIT"),
    AMERICAN_EXPRESS_CREDIT("American Express Credit Card", "CARD", "CREDIT"),
    DISCOVER_CREDIT("Discover Credit Card", "CARD", "CREDIT"),
    JCB_CREDIT("JCB Credit Card", "CARD", "CREDIT"),
    DINERS_CLUB_CREDIT("Diners Club Credit Card", "CARD", "CREDIT"),
    
    // Debit Cards
    VISA_DEBIT("Visa Debit Card", "CARD", "DEBIT"),
    MASTERCARD_DEBIT("Mastercard Debit Card", "CARD", "DEBIT"),
    MAESTRO_DEBIT("Maestro Debit Card", "CARD", "DEBIT"),
    ELECTRON_DEBIT("Visa Electron Debit Card", "CARD", "DEBIT"),
    
    // Prepaid Cards
    VISA_PREPAID("Visa Prepaid Card", "CARD", "PREPAID"),
    MASTERCARD_PREPAID("Mastercard Prepaid Card", "CARD", "PREPAID"),
    GIFT_CARD("Gift Card", "CARD", "PREPAID"),
    
    // Mobile Money
    MTN_MOBILE_MONEY("MTN Mobile Money", "MOBILE_MONEY", "MOBILE"),
    AIRTEL_MONEY("Airtel Money", "MOBILE_MONEY", "MOBILE"),
    ORANGE_MONEY("Orange Money", "MOBILE_MONEY", "MOBILE"),
    VODAFONE_CASH("Vodafone Cash", "MOBILE_MONEY", "MOBILE"),
    SAFARICOM_MPESA("Safaricom M-Pesa", "MOBILE_MONEY", "MOBILE"),
    TIGO_PESA("Tigo Pesa", "MOBILE_MONEY", "MOBILE"),
    ECONET_ECONET("Econet EcoCash", "MOBILE_MONEY", "MOBILE"),
    TELKOM_MPESA("Telkom M-Pesa", "MOBILE_MONEY", "MOBILE"),
    
    // Bank Transfers
    BANK_TRANSFER("Bank Transfer", "BANK_TRANSFER", "TRANSFER"),
    ACH_TRANSFER("ACH Transfer", "BANK_TRANSFER", "TRANSFER"),
    WIRE_TRANSFER("Wire Transfer", "BANK_TRANSFER", "TRANSFER"),
    SEPA_TRANSFER("SEPA Transfer", "BANK_TRANSFER", "TRANSFER"),
    SWIFT_TRANSFER("SWIFT Transfer", "BANK_TRANSFER", "TRANSFER"),
    FEDWIRE_TRANSFER("Fedwire Transfer", "BANK_TRANSFER", "TRANSFER"),
    CHAPS_TRANSFER("CHAPS Transfer", "BANK_TRANSFER", "TRANSFER"),
    BACS_TRANSFER("BACS Transfer", "BANK_TRANSFER", "TRANSFER"),
    FASTER_PAYMENTS("Faster Payments", "BANK_TRANSFER", "TRANSFER"),
    
    // Digital Wallets
    PAYPAL("PayPal", "DIGITAL_WALLET", "WALLET"),
    APPLE_PAY("Apple Pay", "DIGITAL_WALLET", "WALLET"),
    GOOGLE_PAY("Google Pay", "DIGITAL_WALLET", "WALLET"),
    SAMSUNG_PAY("Samsung Pay", "DIGITAL_WALLET", "WALLET"),
    AMAZON_PAY("Amazon Pay", "DIGITAL_WALLET", "WALLET"),
    VENMO("Venmo", "DIGITAL_WALLET", "WALLET"),
    CASH_APP("Cash App", "DIGITAL_WALLET", "WALLET"),
    ZELLE("Zelle", "DIGITAL_WALLET", "WALLET"),
    ALIPAY("Alipay", "DIGITAL_WALLET", "WALLET"),
    WECHAT_PAY("WeChat Pay", "DIGITAL_WALLET", "WALLET"),
    SKRILL("Skrill", "DIGITAL_WALLET", "WALLET"),
    NETELLER("Neteller", "DIGITAL_WALLET", "WALLET"),
    WEBMONEY("WebMoney", "DIGITAL_WALLET", "WALLET"),
    PERFECT_MONEY("Perfect Money", "DIGITAL_WALLET", "WALLET"),
    PAYONEER("Payoneer", "DIGITAL_WALLET", "WALLET"),
    PAYZA("Payza", "DIGITAL_WALLET", "WALLET"),
    OKPAY("OKPay", "DIGITAL_WALLET", "WALLET"),
    SOLIDTRUST_PAY("SolidTrust Pay", "DIGITAL_WALLET", "WALLET"),
    EGO_PAY("EgoPay", "DIGITAL_WALLET", "WALLET"),
    PAYSAFECARD("Paysafecard", "DIGITAL_WALLET", "WALLET"),
    
    // QR Code Payments
    QR_PAYMENT("QR Code Payment", "QR_PAYMENT", "QR"),
    WECHAT_QR("WeChat QR Payment", "QR_PAYMENT", "QR"),
    ALIPAY_QR("Alipay QR Payment", "QR_PAYMENT", "QR"),
    PAYPAL_QR("PayPal QR Payment", "QR_PAYMENT", "QR"),
    GOOGLE_PAY_QR("Google Pay QR", "QR_PAYMENT", "QR"),
    APPLE_PAY_QR("Apple Pay QR", "QR_PAYMENT", "QR"),
    
    // Cryptocurrency
    BITCOIN("Bitcoin", "CRYPTOCURRENCY", "CRYPTO"),
    ETHEREUM("Ethereum", "CRYPTOCURRENCY", "CRYPTO"),
    LITECOIN("Litecoin", "CRYPTOCURRENCY", "CRYPTO"),
    RIPPLE("Ripple", "CRYPTOCURRENCY", "CRYPTO"),
    BITCOIN_CASH("Bitcoin Cash", "CRYPTOCURRENCY", "CRYPTO"),
    DASH("Dash", "CRYPTOCURRENCY", "CRYPTO"),
    MONERO("Monero", "CRYPTOCURRENCY", "CRYPTO"),
    ZCASH("Zcash", "CRYPTOCURRENCY", "CRYPTO"),
    STELLAR("Stellar", "CRYPTOCURRENCY", "CRYPTO"),
    CARDANO("Cardano", "CRYPTOCURRENCY", "CRYPTO"),
    POLKADOT("Polkadot", "CRYPTOCURRENCY", "CRYPTO"),
    CHAINLINK("Chainlink", "CRYPTOCURRENCY", "CRYPTO"),
    UNISWAP("Uniswap", "CRYPTOCURRENCY", "CRYPTO"),
    DOGECOIN("Dogecoin", "CRYPTOCURRENCY", "CRYPTO"),
    SHIBA_INU("Shiba Inu", "CRYPTOCURRENCY", "CRYPTO"),
    
    // Cash Payments
    CASH_DEPOSIT("Cash Deposit", "CASH", "CASH"),
    CASH_WITHDRAWAL("Cash Withdrawal", "CASH", "CASH"),
    CASH_PAYMENT("Cash Payment", "CASH", "CASH"),
    CASH_ON_DELIVERY("Cash on Delivery", "CASH", "CASH"),
    
    // Check Payments
    PERSONAL_CHECK("Personal Check", "CHECK", "CHECK"),
    BUSINESS_CHECK("Business Check", "CHECK", "CHECK"),
    CASHIERS_CHECK("Cashier's Check", "CHECK", "CHECK"),
    CERTIFIED_CHECK("Certified Check", "CHECK", "CHECK"),
    MONEY_ORDER("Money Order", "CHECK", "CHECK"),
    TRAVELERS_CHECK("Traveler's Check", "CHECK", "CHECK"),
    
    // Money Orders
    WESTERN_UNION("Western Union", "MONEY_ORDER", "MONEY_ORDER"),
    MONEYGRAM("MoneyGram", "MONEY_ORDER", "MONEY_ORDER"),
    RIA("Ria Money Transfer", "MONEY_ORDER", "MONEY_ORDER"),
    WORLDREMIT("WorldRemit", "MONEY_ORDER", "MONEY_ORDER"),
    REMITLY("Remitly", "MONEY_ORDER", "MONEY_ORDER"),
    TRANSFERWISE("TransferWise", "MONEY_ORDER", "MONEY_ORDER"),
    WISE("Wise", "MONEY_ORDER", "MONEY_ORDER"),
    
    // Buy Now Pay Later
    KLARNA("Klarna", "BNPL", "BNPL"),
    AFTERPAY("Afterpay", "BNPL", "BNPL"),
    CLEARPAY("Clearpay", "BNPL", "BNPL"),
    SEZZLE("Sezzle", "BNPL", "BNPL"),
    ZIP("Zip", "BNPL", "BNPL"),
    QUADPAY("Quadpay", "BNPL", "BNPL"),
    SPLITIT("Splitit", "BNPL", "BNPL"),
    AFFIRM("Affirm", "BNPL", "BNPL"),
    
    // Installment Payments
    INSTALLMENT_PLAN("Installment Plan", "INSTALLMENT", "INSTALLMENT"),
    LAYAWAY("Layaway", "INSTALLMENT", "INSTALLMENT"),
    FINANCING("Financing", "INSTALLMENT", "INSTALLMENT"),
    CREDIT_PLAN("Credit Plan", "INSTALLMENT", "INSTALLMENT"),
    
    // Subscription Payments
    RECURRING_PAYMENT("Recurring Payment", "SUBSCRIPTION", "SUBSCRIPTION"),
    MONTHLY_SUBSCRIPTION("Monthly Subscription", "SUBSCRIPTION", "SUBSCRIPTION"),
    YEARLY_SUBSCRIPTION("Yearly Subscription", "SUBSCRIPTION", "SUBSCRIPTION"),
    WEEKLY_SUBSCRIPTION("Weekly Subscription", "SUBSCRIPTION", "SUBSCRIPTION"),
    DAILY_SUBSCRIPTION("Daily Subscription", "SUBSCRIPTION", "SUBSCRIPTION"),
    
    // Loyalty Points
    LOYALTY_POINTS("Loyalty Points", "LOYALTY", "POINTS"),
    REWARD_POINTS("Reward Points", "LOYALTY", "POINTS"),
    CASHBACK("Cashback", "LOYALTY", "CASHBACK"),
    MILES("Airline Miles", "LOYALTY", "MILES"),
    CREDITS("Credits", "LOYALTY", "CREDITS"),
    
    // Vouchers and Coupons
    VOUCHER("Voucher", "VOUCHER", "VOUCHER"),
    COUPON("Coupon", "VOUCHER", "COUPON"),
    GIFT_CERTIFICATE("Gift Certificate", "VOUCHER", "GIFT_CERTIFICATE"),
    PROMO_CODE("Promo Code", "VOUCHER", "PROMO_CODE"),
    DISCOUNT_CODE("Discount Code", "VOUCHER", "DISCOUNT_CODE"),
    
    // Insurance and Protection
    PAYMENT_PROTECTION("Payment Protection", "INSURANCE", "PROTECTION"),
    FRAUD_PROTECTION("Fraud Protection", "INSURANCE", "PROTECTION"),
    CHARGEBACK_PROTECTION("Chargeback Protection", "INSURANCE", "PROTECTION"),
    
    // Escrow Services
    ESCROW("Escrow", "ESCROW", "ESCROW"),
    ESCROW_RELEASE("Escrow Release", "ESCROW", "ESCROW"),
    ESCROW_REFUND("Escrow Refund", "ESCROW", "ESCROW"),
    
    // Other Methods
    BARTER("Barter", "OTHER", "BARTER"),
    TRADE("Trade", "OTHER", "TRADE"),
    EXCHANGE("Exchange", "OTHER", "EXCHANGE"),
    DONATION("Donation", "OTHER", "DONATION"),
    GRANT("Grant", "OTHER", "GRANT"),
    SCHOLARSHIP("Scholarship", "OTHER", "SCHOLARSHIP"),
    COMPENSATION("Compensation", "OTHER", "COMPENSATION"),
    REIMBURSEMENT("Reimbursement", "OTHER", "REIMBURSEMENT"),
    REFUND("Refund", "OTHER", "REFUND"),
    REVERSAL("Reversal", "OTHER", "REVERSAL"),
    CHARGEBACK("Chargeback", "OTHER", "CHARGEBACK"),
    DISPUTE("Dispute", "OTHER", "DISPUTE"),
    SETTLEMENT("Settlement", "OTHER", "SETTLEMENT"),
    COMMISSION("Commission", "OTHER", "COMMISSION"),
    FEE("Fee", "OTHER", "FEE"),
    BONUS("Bonus", "OTHER", "BONUS"),
    REWARD("Reward", "OTHER", "REWARD"),
    INTEREST("Interest", "OTHER", "INTEREST"),
    DIVIDEND("Dividend", "OTHER", "DIVIDEND"),
    CAPITAL_GAIN("Capital Gain", "OTHER", "CAPITAL_GAIN"),
    CAPITAL_LOSS("Capital Loss", "OTHER", "CAPITAL_LOSS"),
    DEPRECIATION("Depreciation", "OTHER", "DEPRECIATION"),
    AMORTIZATION("Amortization", "OTHER", "AMORTIZATION"),
    PROVISION("Provision", "OTHER", "PROVISION"),
    RESERVE("Reserve", "OTHER", "RESERVE"),
    CONTINGENCY("Contingency", "OTHER", "CONTINGENCY"),
    EMERGENCY("Emergency", "OTHER", "EMERGENCY"),
    MAINTENANCE("Maintenance", "OTHER", "MAINTENANCE"),
    REPAIR("Repair", "OTHER", "REPAIR"),
    UPGRADE("Upgrade", "OTHER", "UPGRADE"),
    RENEWAL("Renewal", "OTHER", "RENEWAL"),
    EXTENSION("Extension", "OTHER", "EXTENSION"),
    TERMINATION("Termination", "OTHER", "TERMINATION"),
    CANCELLATION("Cancellation", "OTHER", "CANCELLATION"),
    SUSPENSION("Suspension", "OTHER", "SUSPENSION"),
    REACTIVATION("Reactivation", "OTHER", "REACTIVATION"),
    ACTIVATION("Activation", "OTHER", "ACTIVATION"),
    DEACTIVATION("Deactivation", "OTHER", "DEACTIVATION"),
    REGISTRATION("Registration", "OTHER", "REGISTRATION"),
    VERIFICATION("Verification", "OTHER", "VERIFICATION"),
    VALIDATION("Validation", "OTHER", "VALIDATION"),
    AUTHENTICATION("Authentication", "OTHER", "AUTHENTICATION"),
    AUTHORIZATION("Authorization", "OTHER", "AUTHORIZATION"),
    APPROVAL("Approval", "OTHER", "APPROVAL"),
    REJECTION("Rejection", "OTHER", "REJECTION"),
    PENDING("Pending", "OTHER", "PENDING"),
    PROCESSING("Processing", "OTHER", "PROCESSING"),
    COMPLETED("Completed", "OTHER", "COMPLETED"),
    FAILED("Failed", "OTHER", "FAILED"),
    CANCELLED("Cancelled", "OTHER", "CANCELLED"),
    EXPIRED("Expired", "OTHER", "EXPIRED"),
    TIMEOUT("Timeout", "OTHER", "TIMEOUT"),
    ERROR("Error", "OTHER", "ERROR"),
    UNKNOWN("Unknown", "OTHER", "UNKNOWN");
    
    private final String displayName;
    private final String category;
    private final String subCategory;
    
    PaymentMethod(String displayName, String category, String subCategory) {
        this.displayName = displayName;
        this.category = category;
        this.subCategory = subCategory;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public String getSubCategory() {
        return subCategory;
    }
    
    /**
     * Check if this payment method belongs to a specific category
     */
    public boolean isCategory(String category) {
        return this.category.equalsIgnoreCase(category);
    }
    
    /**
     * Check if this payment method belongs to a specific sub-category
     */
    public boolean isSubCategory(String subCategory) {
        return this.subCategory.equalsIgnoreCase(subCategory);
    }
    
    /**
     * Check if this is a card payment method
     */
    public boolean isCardPayment() {
        return isCategory("CARD");
    }
    
    /**
     * Check if this is a credit card payment method
     */
    public boolean isCreditCard() {
        return isCardPayment() && isSubCategory("CREDIT");
    }
    
    /**
     * Check if this is a debit card payment method
     */
    public boolean isDebitCard() {
        return isCardPayment() && isSubCategory("DEBIT");
    }
    
    /**
     * Check if this is a prepaid card payment method
     */
    public boolean isPrepaidCard() {
        return isCardPayment() && isSubCategory("PREPAID");
    }
    
    /**
     * Check if this is a mobile money payment method
     */
    public boolean isMobileMoney() {
        return isCategory("MOBILE_MONEY");
    }
    
    /**
     * Check if this is a bank transfer payment method
     */
    public boolean isBankTransfer() {
        return isCategory("BANK_TRANSFER");
    }
    
    /**
     * Check if this is a digital wallet payment method
     */
    public boolean isDigitalWallet() {
        return isCategory("DIGITAL_WALLET");
    }
    
    /**
     * Check if this is a QR payment method
     */
    public boolean isQRPayment() {
        return isCategory("QR_PAYMENT");
    }
    
    /**
     * Check if this is a cryptocurrency payment method
     */
    public boolean isCryptocurrency() {
        return isCategory("CRYPTOCURRENCY");
    }
    
    /**
     * Check if this is a cash payment method
     */
    public boolean isCashPayment() {
        return isCategory("CASH");
    }
    
    /**
     * Check if this is a check payment method
     */
    public boolean isCheckPayment() {
        return isCategory("CHECK");
    }
    
    /**
     * Check if this is a money order payment method
     */
    public boolean isMoneyOrder() {
        return isCategory("MONEY_ORDER");
    }
    
    /**
     * Check if this is a buy now pay later payment method
     */
    public boolean isBNPL() {
        return isCategory("BNPL");
    }
    
    /**
     * Check if this is an installment payment method
     */
    public boolean isInstallment() {
        return isCategory("INSTALLMENT");
    }
    
    /**
     * Check if this is a subscription payment method
     */
    public boolean isSubscription() {
        return isCategory("SUBSCRIPTION");
    }
    
    /**
     * Check if this is a loyalty points payment method
     */
    public boolean isLoyaltyPoints() {
        return isCategory("LOYALTY");
    }
    
    /**
     * Check if this is a voucher payment method
     */
    public boolean isVoucher() {
        return isCategory("VOUCHER");
    }
    
    /**
     * Check if this is an insurance payment method
     */
    public boolean isInsurance() {
        return isCategory("INSURANCE");
    }
    
    /**
     * Check if this is an escrow payment method
     */
    public boolean isEscrow() {
        return isCategory("ESCROW");
    }
    
    /**
     * Get all payment methods for a specific category
     */
    public static PaymentMethod[] getByCategory(String category) {
        return java.util.Arrays.stream(values())
                .filter(method -> method.isCategory(category))
                .toArray(PaymentMethod[]::new);
    }
    
    /**
     * Get all payment methods for a specific sub-category
     */
    public static PaymentMethod[] getBySubCategory(String subCategory) {
        return java.util.Arrays.stream(values())
                .filter(method -> method.isSubCategory(subCategory))
                .toArray(PaymentMethod[]::new);
    }
    
    /**
     * Get all card payment methods
     */
    public static PaymentMethod[] getCardPaymentMethods() {
        return getByCategory("CARD");
    }
    
    /**
     * Get all credit card payment methods
     */
    public static PaymentMethod[] getCreditCardMethods() {
        return getBySubCategory("CREDIT");
    }
    
    /**
     * Get all debit card payment methods
     */
    public static PaymentMethod[] getDebitCardMethods() {
        return getBySubCategory("DEBIT");
    }
    
    /**
     * Get all prepaid card payment methods
     */
    public static PaymentMethod[] getPrepaidCardMethods() {
        return getBySubCategory("PREPAID");
    }
    
    /**
     * Get all mobile money payment methods
     */
    public static PaymentMethod[] getMobileMoneyMethods() {
        return getByCategory("MOBILE_MONEY");
    }
    
    /**
     * Get all digital wallet payment methods
     */
    public static PaymentMethod[] getDigitalWalletMethods() {
        return getByCategory("DIGITAL_WALLET");
    }
    
    /**
     * Get all cryptocurrency payment methods
     */
    public static PaymentMethod[] getCryptocurrencyMethods() {
        return getByCategory("CRYPTOCURRENCY");
    }
    
    /**
     * Get all buy now pay later payment methods
     */
    public static PaymentMethod[] getBNPLMethods() {
        return getByCategory("BNPL");
    }
}
