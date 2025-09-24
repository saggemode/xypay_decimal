package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "liquidity_positions")
public class LiquidityPosition {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "position_date", nullable = false)
    private LocalDate positionDate;
    
    @Column(name = "opening_balance", nullable = false)
    private BigDecimal openingBalance;
    
    @Column(name = "closing_balance", nullable = false)
    private BigDecimal closingBalance;
    
    @Column(name = "total_inflows")
    private BigDecimal totalInflows = BigDecimal.ZERO;
    
    @Column(name = "total_outflows")
    private BigDecimal totalOutflows = BigDecimal.ZERO;
    
    @Column(name = "net_position")
    private BigDecimal netPosition;
    
    @Column(name = "available_liquidity")
    private BigDecimal availableLiquidity;
    
    @Column(name = "committed_liquidity")
    private BigDecimal committedLiquidity;
    
    @Column(name = "liquidity_ratio")
    private BigDecimal liquidityRatio;
    
    @Column(name = "minimum_required")
    private BigDecimal minimumRequired;
    
    @Column(name = "excess_liquidity")
    private BigDecimal excessLiquidity;
    
    @Column(name = "liquidity_risk_level")
    private String liquidityRiskLevel; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(name = "stress_test_result")
    private String stressTestResult;
    
    @Column(name = "regulatory_requirement")
    private BigDecimal regulatoryRequirement;
    
    @Column(name = "internal_requirement")
    private BigDecimal internalRequirement;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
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
