package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sub_accounts",
    uniqueConstraints = @UniqueConstraint(columnNames = {"sub_account_number"}),
    indexes = {
        @Index(name = "idx_sub_account_number", columnList = "sub_account_number"),
        @Index(name = "idx_sub_account_parent", columnList = "parent_account_id"),
        @Index(name = "idx_sub_account_customer", columnList = "customer_id"),
        @Index(name = "idx_sub_account_type", columnList = "sub_account_type"),
        @Index(name = "idx_sub_account_status", columnList = "status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class SubAccount extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_account_id", nullable = false)
    private Account parentAccount;

    @Column(name = "sub_account_number", length = 25, nullable = false, unique = true)
    private String subAccountNumber;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "sub_account_name", length = 255, nullable = false)
    private String subAccountName;

    @Enumerated(EnumType.STRING)
    @Column(name = "sub_account_type", length = 50, nullable = false)
    private SubAccountType subAccountType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private SubAccountStatus status = SubAccountStatus.ACTIVE;

    @Column(name = "balance", precision = 19, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "available_balance", precision = 19, scale = 2, nullable = false)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "NGN";

    @Column(name = "purpose", length = 100)
    private String purpose; // e.g., "Emergency Fund", "Vacation Savings", "Business Operations"

    @Column(name = "allocation_percentage", precision = 5, scale = 2)
    private BigDecimal allocationPercentage; // Percentage of parent account balance

    @Column(name = "auto_transfer_enabled")
    private Boolean autoTransferEnabled = false;

    @Column(name = "auto_transfer_amount", precision = 19, scale = 2)
    private BigDecimal autoTransferAmount;

    @Column(name = "auto_transfer_frequency", length = 20)
    private String autoTransferFrequency; // DAILY, WEEKLY, MONTHLY

    @Column(name = "minimum_balance", precision = 19, scale = 2)
    private BigDecimal minimumBalance = BigDecimal.ZERO;

    @Column(name = "maximum_balance", precision = 19, scale = 2)
    private BigDecimal maximumBalance;

    @Column(name = "daily_transaction_limit", precision = 19, scale = 2)
    private BigDecimal dailyTransactionLimit;

    @Column(name = "monthly_transaction_limit", precision = 19, scale = 2)
    private BigDecimal monthlyTransactionLimit;

    @Column(name = "opened_date", nullable = false)
    private LocalDateTime openedDate;

    @Column(name = "closed_date")
    private LocalDateTime closedDate;

    @Column(name = "last_activity_date")
    private LocalDateTime lastActivityDate;

    @Column(name = "is_virtual")
    private Boolean isVirtual = false; // Virtual accounts for specific purposes

    @Column(name = "virtual_account_purpose", length = 100)
    private String virtualAccountPurpose; // e.g., "Online Shopping", "Bill Payments"

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate; // For temporary virtual accounts

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum SubAccountType {
        SAVINGS_POCKET,
        EMERGENCY_FUND,
        INVESTMENT_POOL,
        BUSINESS_OPERATIONS,
        BILL_PAYMENT,
        VACATION_FUND,
        EDUCATION_FUND,
        RETIREMENT_FUND,
        VIRTUAL_ACCOUNT,
        TEMPORARY_ACCOUNT,
        ESCROW_ACCOUNT,
        TRUST_ACCOUNT
    }

    public enum SubAccountStatus {
        ACTIVE, INACTIVE, SUSPENDED, CLOSED, DORMANT, EXPIRED
    }
}
