package com.xypay.treasury.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class LiquidityAnalysisRequest {
    private String currency;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String analysisType; // DAILY, WEEKLY, MONTHLY, QUARTERLY
    private Boolean includeStressTest = false;
    private Boolean includeRegulatoryRequirements = true;
    private Boolean includeInternalRequirements = true;
    private String stressTestScenario; // MILD, MODERATE, SEVERE, EXTREME
}
