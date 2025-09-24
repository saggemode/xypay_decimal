package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "portfolio_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate;

    @Column(name = "total_loans", nullable = false)
    private Long totalLoans;

    @Column(name = "total_exposure", nullable = false)
    private BigDecimal totalExposure;

    @Column(name = "performing_loans", nullable = false)
    private Long performingLoans;

    @Column(name = "non_performing_loans", nullable = false)
    private Long nonPerformingLoans;

    @Column(name = "overdue_loans", nullable = false)
    private Long overdueLoans;

    @Column(name = "defaulted_loans", nullable = false)
    private Long defaultedLoans;

    @Column(name = "written_off_loans", nullable = false)
    private Long writtenOffLoans;

    @Column(name = "performing_exposure")
    private BigDecimal performingExposure;

    @Column(name = "non_performing_exposure")
    private BigDecimal nonPerformingExposure;

    @Column(name = "overdue_exposure")
    private BigDecimal overdueExposure;

    @Column(name = "defaulted_exposure")
    private BigDecimal defaultedExposure;

    @Column(name = "written_off_exposure")
    private BigDecimal writtenOffExposure;

    @Column(name = "default_rate")
    private BigDecimal defaultRate;

    @Column(name = "delinquency_rate")
    private BigDecimal delinquencyRate;

    @Column(name = "recovery_rate")
    private BigDecimal recoveryRate;

    @Column(name = "provision_for_losses")
    private BigDecimal provisionForLosses;

    @Column(name = "net_exposure")
    private BigDecimal netExposure;

    @Column(name = "average_loan_size")
    private BigDecimal averageLoanSize;

    @Column(name = "weighted_average_interest_rate")
    private BigDecimal weightedAverageInterestRate;

    @Column(name = "weighted_average_tenure")
    private BigDecimal weightedAverageTenure;

    @Column(name = "concentration_risk")
    private BigDecimal concentrationRisk;

    @Column(name = "sector_concentration")
    private String sectorConcentration; // JSON

    @Column(name = "geographic_concentration")
    private String geographicConcentration; // JSON

    @Column(name = "risk_distribution")
    private String riskDistribution; // JSON

    @Column(name = "age_distribution")
    private String ageDistribution; // JSON

    @Column(name = "size_distribution")
    private String sizeDistribution; // JSON

    @Column(name = "interest_rate_distribution")
    private String interestRateDistribution; // JSON

    @Column(name = "tenure_distribution")
    private String tenureDistribution; // JSON

    @Column(name = "capital_adequacy_ratio")
    private BigDecimal capitalAdequacyRatio;

    @Column(name = "liquidity_ratio")
    private BigDecimal liquidityRatio;

    @Column(name = "leverage_ratio")
    private BigDecimal leverageRatio;

    @Column(name = "return_on_assets")
    private BigDecimal returnOnAssets;

    @Column(name = "return_on_equity")
    private BigDecimal returnOnEquity;

    @Column(name = "net_interest_margin")
    private BigDecimal netInterestMargin;

    @Column(name = "cost_to_income_ratio")
    private BigDecimal costToIncomeRatio;

    @Column(name = "loan_loss_provision_ratio")
    private BigDecimal loanLossProvisionRatio;

    @Column(name = "regulatory_capital_ratio")
    private BigDecimal regulatoryCapitalRatio;

    @Column(name = "tier1_capital_ratio")
    private BigDecimal tier1CapitalRatio;

    @Column(name = "tier2_capital_ratio")
    private BigDecimal tier2CapitalRatio;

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
