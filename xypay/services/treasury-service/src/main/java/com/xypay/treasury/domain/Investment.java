package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "investments")
public class Investment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "investment_reference", nullable = false, unique = true)
    private String investmentReference;
    
    @Column(name = "investment_type", nullable = false)
    private String investmentType; // BOND, STOCK, MUTUAL_FUND, CD, MONEY_MARKET, TREASURY_BILL
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "principal_amount", nullable = false)
    private BigDecimal principalAmount;
    
    @Column(name = "current_value")
    private BigDecimal currentValue;
    
    @Column(name = "interest_rate")
    private BigDecimal interestRate;
    
    @Column(name = "maturity_date")
    private LocalDate maturityDate;
    
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;
    
    @Column(name = "issuer_name")
    private String issuerName;
    
    @Column(name = "issuer_rating")
    private String issuerRating;
    
    @Column(name = "cusip_number")
    private String cusipNumber;
    
    @Column(name = "isin_number")
    private String isinNumber;
    
    @Column(name = "quantity")
    private BigDecimal quantity;
    
    @Column(name = "unit_price")
    private BigDecimal unitPrice;
    
    @Column(name = "coupon_rate")
    private BigDecimal couponRate;
    
    @Column(name = "coupon_frequency")
    private String couponFrequency; // MONTHLY, QUARTERLY, SEMI_ANNUAL, ANNUAL
    
    @Column(name = "next_coupon_date")
    private LocalDate nextCouponDate;
    
    @Column(name = "status", nullable = false)
    private String status = "ACTIVE"; // ACTIVE, MATURED, SOLD, DEFAULTED
    
    @Column(name = "risk_rating")
    private String riskRating; // AAA, AA, A, BBB, BB, B, CCC, CC, C, D
    
    @Column(name = "liquidity_rating")
    private String liquidityRating; // HIGH, MEDIUM, LOW
    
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
