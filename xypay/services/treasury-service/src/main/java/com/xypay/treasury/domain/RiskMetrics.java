package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "risk_metrics")
public class RiskMetrics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate;
    
    @Column(name = "currency", nullable = false)
    private String currency;
    
    @Column(name = "total_exposure", nullable = false)
    private BigDecimal totalExposure;
    
    @Column(name = "credit_risk", nullable = false)
    private BigDecimal creditRisk;
    
    @Column(name = "market_risk", nullable = false)
    private BigDecimal marketRisk;
    
    @Column(name = "operational_risk", nullable = false)
    private BigDecimal operationalRisk;
    
    @Column(name = "liquidity_risk", nullable = false)
    private BigDecimal liquidityRisk;
    
    @Column(name = "concentration_risk")
    private BigDecimal concentrationRisk;
    
    @Column(name = "currency_risk")
    private BigDecimal currencyRisk;
    
    @Column(name = "interest_rate_risk")
    private BigDecimal interestRateRisk;
    
    @Column(name = "overall_risk_rating", nullable = false)
    private String overallRiskRating; // LOW, MEDIUM, HIGH, CRITICAL
    
    @Column(name = "var_95_percent")
    private BigDecimal var95Percent;
    
    @Column(name = "var_99_percent")
    private BigDecimal var99Percent;
    
    @Column(name = "expected_shortfall")
    private BigDecimal expectedShortfall;
    
    @Column(name = "stress_test_loss")
    private BigDecimal stressTestLoss;
    
    @Column(name = "risk_capital")
    private BigDecimal riskCapital;
    
    @Column(name = "risk_adjusted_return")
    private BigDecimal riskAdjustedReturn;
    
    @Column(name = "sharpe_ratio")
    private BigDecimal sharpeRatio;
    
    @Column(name = "max_drawdown")
    private BigDecimal maxDrawdown;
    
    @Column(name = "volatility")
    private BigDecimal volatility;
    
    @Column(name = "correlation_matrix")
    @Lob
    private String correlationMatrix;
    
    @Column(name = "covariance_matrix")
    @Lob
    private String covarianceMatrix;
    
    @Column(name = "monte_carlo_simulations")
    private Integer monteCarloSimulations;
    
    @Column(name = "confidence_level")
    private BigDecimal confidenceLevel;
    
    @Column(name = "time_horizon_days")
    private Integer timeHorizonDays;
    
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
