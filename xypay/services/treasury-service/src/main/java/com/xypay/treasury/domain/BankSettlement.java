package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "bank_settlements")
public class BankSettlement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "settlement_reference", nullable = false, unique = true)
    private String settlementReference;
    
    @Column(name = "settlement_type", nullable = false)
    private String settlementType; // SWIFT, ACH, RTGS, FEDWIRE, SEPA
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    
    @Column(name = "source_bank_code", nullable = false)
    private String sourceBankCode;
    
    @Column(name = "source_bank_name")
    private String sourceBankName;
    
    @Column(name = "source_account_number")
    private String sourceAccountNumber;
    
    @Column(name = "destination_bank_code", nullable = false)
    private String destinationBankCode;
    
    @Column(name = "destination_bank_name")
    private String destinationBankName;
    
    @Column(name = "destination_account_number")
    private String destinationAccountNumber;
    
    @Column(name = "beneficiary_name")
    private String beneficiaryName;
    
    @Column(name = "beneficiary_address")
    private String beneficiaryAddress;
    
    @Column(name = "payment_purpose")
    private String paymentPurpose;
    
    @Column(name = "value_date", nullable = false)
    private LocalDate valueDate;
    
    @Column(name = "settlement_date")
    private LocalDate settlementDate;
    
    @Column(name = "status", nullable = false)
    private String status = "INITIATED"; // INITIATED, PENDING, PROCESSING, SETTLED, FAILED, CANCELLED
    
    @Column(name = "swift_message_id")
    private String swiftMessageId;
    
    @Column(name = "ach_trace_number")
    private String achTraceNumber;
    
    @Column(name = "fees")
    private BigDecimal fees = BigDecimal.ZERO;
    
    @Column(name = "exchange_rate")
    private BigDecimal exchangeRate;
    
    @Column(name = "original_currency")
    private String originalCurrency;
    
    @Column(name = "original_amount")
    private BigDecimal originalAmount;
    
    @Column(name = "priority")
    private String priority = "NORMAL"; // URGENT, HIGH, NORMAL, LOW
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "approved_by")
    private String approvedBy;
    
    @Column(name = "approval_date")
    private LocalDateTime approvalDate;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
