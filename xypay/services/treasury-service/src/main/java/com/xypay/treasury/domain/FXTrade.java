package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "fx_trades")
public class FXTrade {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "trade_reference", nullable = false, unique = true)
    private String tradeReference;
    
    @Column(name = "trade_type", nullable = false)
    private String tradeType; // SPOT, FORWARD, SWAP, OPTION
    
    @Column(name = "base_currency", nullable = false)
    private String baseCurrency;
    
    @Column(name = "quote_currency", nullable = false)
    private String quoteCurrency;
    
    @Column(name = "base_amount", nullable = false)
    private BigDecimal baseAmount;
    
    @Column(name = "quote_amount", nullable = false)
    private BigDecimal quoteAmount;
    
    @Column(name = "exchange_rate", nullable = false)
    private BigDecimal exchangeRate;
    
    @Column(name = "trade_date", nullable = false)
    private LocalDate tradeDate;
    
    @Column(name = "value_date", nullable = false)
    private LocalDate valueDate;
    
    @Column(name = "settlement_date")
    private LocalDate settlementDate;
    
    @Column(name = "counterparty")
    private String counterparty;
    
    @Column(name = "counterparty_bank")
    private String counterpartyBank;
    
    @Column(name = "counterparty_swift")
    private String counterpartySwift;
    
    @Column(name = "our_bank")
    private String ourBank;
    
    @Column(name = "our_swift")
    private String ourSwift;
    
    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, CONFIRMED, SETTLED, FAILED, CANCELLED
    
    @Column(name = "confirmation_number")
    private String confirmationNumber;
    
    @Column(name = "trade_direction")
    private String tradeDirection; // BUY, SELL
    
    @Column(name = "profit_loss")
    private BigDecimal profitLoss;
    
    @Column(name = "commission")
    private BigDecimal commission;
    
    @Column(name = "spread")
    private BigDecimal spread;
    
    @Column(name = "market_rate")
    private BigDecimal marketRate;
    
    @Column(name = "hedge_ratio")
    private BigDecimal hedgeRatio;
    
    @Column(name = "risk_category")
    private String riskCategory; // LOW, MEDIUM, HIGH
    
    @Column(name = "regulatory_reporting")
    private Boolean regulatoryReporting = false;
    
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
