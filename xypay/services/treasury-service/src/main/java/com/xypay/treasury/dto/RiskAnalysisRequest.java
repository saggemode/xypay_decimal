package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RiskAnalysisRequest {
    private String currency;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String riskType; // CREDIT, MARKET, OPERATIONAL, LIQUIDITY, CONCENTRATION, CURRENCY, INTEREST_RATE
    private BigDecimal confidenceLevel = new BigDecimal("0.95");
    private Integer timeHorizonDays = 1;
    private Integer monteCarloSimulations = 10000;
    private Boolean includeStressTest = true;
    private String stressTestScenario; // MILD, MODERATE, SEVERE, EXTREME
    private Boolean includeCorrelationAnalysis = true;
    private Boolean includeVaR = true;
    private Boolean includeExpectedShortfall = true;
}
