package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessmentResponse {

    private Integer riskScore;
    private String riskLevel; // LOW, MEDIUM, HIGH, VERY_HIGH
    private Integer creditScore;
    private BigDecimal debtToIncomeRatio;
    private BigDecimal loanToValueRatio;
    private String employmentStability;
    private String industryRisk;
    private BigDecimal riskAdjustedRate;
    private Map<String, String> recommendations;
    private Map<String, Object> externalCreditData;
    private Boolean approved;
    private String rejectionReason;
    private BigDecimal maxRecommendedAmount;
    private Integer maxRecommendedTenure;
    private String riskFactors;
    private String mitigationStrategies;
}
