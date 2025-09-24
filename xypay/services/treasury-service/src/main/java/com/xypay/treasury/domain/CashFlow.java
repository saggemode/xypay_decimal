package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "cash_flows")
public class CashFlow {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    
    @Column(name = "flow_type", nullable = false)
    private String flowType; // INFLOW, OUTFLOW
    
    @Column(name = "category", nullable = false)
    private String category; // OPERATIONAL, INVESTMENT, FINANCING, SETTLEMENT
    
    @Column(name = "sub_category")
    private String subCategory; // CUSTOMER_PAYMENTS, INTERBANK_TRANSFERS, INVESTMENT_RETURNS, etc.
    
    @Column(name = "source_account_id")
    private UUID sourceAccountId;
    
    @Column(name = "destination_account_id")
    private UUID destinationAccountId;
    
    @Column(name = "reference_number")
    private String referenceNumber;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "value_date", nullable = false)
    private LocalDate valueDate;
    
    @Column(name = "settlement_date")
    private LocalDate settlementDate;
    
    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, SETTLED, FAILED, CANCELLED
    
    @Column(name = "priority")
    private String priority = "NORMAL"; // HIGH, NORMAL, LOW
    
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
