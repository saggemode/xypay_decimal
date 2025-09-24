package com.xypay.loan.service;

import com.xypay.loan.dto.RiskAssessmentRequest;
import com.xypay.loan.dto.RiskAssessmentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class RiskAssessmentService {

    @Autowired
    private CreditScoringService creditScoringService;

    @Autowired
    private CreditBureauService creditBureauService;

    public Map<String, Object> assessRisk(RiskAssessmentRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        // Calculate credit score
        Map<String, Object> creditScoreResult = creditScoringService.calculateCreditScore(
            createCreditScoreRequest(request));
        
        // Get external credit data
        Map<String, Object> externalCreditData = creditBureauService.getCreditReport(
            request.getCustomerId());
        
        // Calculate risk factors
        int creditScore = (Integer) creditScoreResult.get("creditScore");
        BigDecimal debtToIncomeRatio = calculateDebtToIncomeRatio(request);
        BigDecimal loanToValueRatio = calculateLoanToValueRatio(request);
        String employmentStability = assessEmploymentStability(request);
        String industryRisk = assessIndustryRisk(request);
        
        // Calculate risk score (0-100, higher is riskier)
        int riskScore = calculateRiskScore(creditScore, debtToIncomeRatio, loanToValueRatio, 
                                         employmentStability, industryRisk, externalCreditData);
        
        // Determine risk level
        String riskLevel = determineRiskLevel(riskScore);
        
        // Calculate risk-adjusted interest rate
        BigDecimal riskAdjustedRate = calculateRiskAdjustedRate(request.getLoanType(), riskScore);
        
        // Generate risk recommendations
        Map<String, String> recommendations = generateRiskRecommendations(riskScore, riskLevel);
        
        result.put("riskScore", riskScore);
        result.put("riskLevel", riskLevel);
        result.put("creditScore", creditScore);
        result.put("debtToIncomeRatio", debtToIncomeRatio);
        result.put("loanToValueRatio", loanToValueRatio);
        result.put("employmentStability", employmentStability);
        result.put("industryRisk", industryRisk);
        result.put("riskAdjustedRate", riskAdjustedRate);
        result.put("recommendations", recommendations);
        result.put("externalCreditData", externalCreditData);
        result.put("approved", riskScore <= 70); // Approve if risk score <= 70
        
        return result;
    }

    private Map<String, Object> createCreditScoreRequest(RiskAssessmentRequest request) {
        Map<String, Object> creditRequest = new HashMap<>();
        creditRequest.put("customerId", request.getCustomerId());
        creditRequest.put("monthlyIncome", request.getMonthlyIncome());
        creditRequest.put("requestedLoanAmount", request.getLoanAmount());
        creditRequest.put("loanType", request.getLoanType());
        return creditRequest;
    }

    private BigDecimal calculateDebtToIncomeRatio(RiskAssessmentRequest request) {
        if (request.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal monthlyDebt = request.getExistingMonthlyPayments() != null ? 
            request.getExistingMonthlyPayments() : BigDecimal.ZERO;
        
        return monthlyDebt.divide(request.getMonthlyIncome(), 4, BigDecimal.ROUND_HALF_UP);
    }

    private BigDecimal calculateLoanToValueRatio(RiskAssessmentRequest request) {
        if (request.getCollateralValue() == null || request.getCollateralValue().compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        
        return request.getLoanAmount().divide(request.getCollateralValue(), 4, BigDecimal.ROUND_HALF_UP);
    }

    private String assessEmploymentStability(RiskAssessmentRequest request) {
        if (request.getEmploymentDurationMonths() == null) {
            return "UNKNOWN";
        }
        
        int months = request.getEmploymentDurationMonths();
        if (months >= 24) {
            return "STABLE";
        } else if (months >= 12) {
            return "MODERATE";
        } else if (months >= 6) {
            return "UNSTABLE";
        } else {
            return "HIGH_RISK";
        }
    }

    private String assessIndustryRisk(RiskAssessmentRequest request) {
        String industry = request.getIndustry();
        if (industry == null) {
            return "UNKNOWN";
        }
        
        switch (industry.toUpperCase()) {
            case "BANKING":
            case "FINANCE":
            case "HEALTHCARE":
            case "EDUCATION":
                return "LOW";
            case "TECHNOLOGY":
            case "MANUFACTURING":
            case "RETAIL":
                return "MEDIUM";
            case "CONSTRUCTION":
            case "HOSPITALITY":
            case "ENTERTAINMENT":
                return "HIGH";
            default:
                return "MEDIUM";
        }
    }

    private int calculateRiskScore(int creditScore, BigDecimal debtToIncomeRatio, 
                                 BigDecimal loanToValueRatio, String employmentStability, 
                                 String industryRisk, Map<String, Object> externalCreditData) {
        int riskScore = 0;
        
        // Credit score factor (0-30 points)
        if (creditScore >= 750) {
            riskScore += 0;
        } else if (creditScore >= 650) {
            riskScore += 10;
        } else if (creditScore >= 550) {
            riskScore += 20;
        } else {
            riskScore += 30;
        }
        
        // Debt-to-income ratio factor (0-25 points)
        if (debtToIncomeRatio.compareTo(new BigDecimal("0.2")) <= 0) {
            riskScore += 0;
        } else if (debtToIncomeRatio.compareTo(new BigDecimal("0.3")) <= 0) {
            riskScore += 5;
        } else if (debtToIncomeRatio.compareTo(new BigDecimal("0.4")) <= 0) {
            riskScore += 15;
        } else {
            riskScore += 25;
        }
        
        // Loan-to-value ratio factor (0-20 points)
        if (loanToValueRatio.compareTo(new BigDecimal("0.8")) <= 0) {
            riskScore += 0;
        } else if (loanToValueRatio.compareTo(new BigDecimal("0.9")) <= 0) {
            riskScore += 10;
        } else {
            riskScore += 20;
        }
        
        // Employment stability factor (0-15 points)
        switch (employmentStability) {
            case "STABLE":
                riskScore += 0;
                break;
            case "MODERATE":
                riskScore += 5;
                break;
            case "UNSTABLE":
                riskScore += 10;
                break;
            case "HIGH_RISK":
                riskScore += 15;
                break;
            default:
                riskScore += 10;
        }
        
        // Industry risk factor (0-10 points)
        switch (industryRisk) {
            case "LOW":
                riskScore += 0;
                break;
            case "MEDIUM":
                riskScore += 5;
                break;
            case "HIGH":
                riskScore += 10;
                break;
            default:
                riskScore += 5;
        }
        
        // External credit data factor (0-10 points)
        if (externalCreditData != null) {
            Boolean hasDelinquencies = (Boolean) externalCreditData.get("hasDelinquencies");
            Boolean hasBankruptcies = (Boolean) externalCreditData.get("hasBankruptcies");
            
            if (hasBankruptcies != null && hasBankruptcies) {
                riskScore += 10;
            } else if (hasDelinquencies != null && hasDelinquencies) {
                riskScore += 5;
            }
        }
        
        return Math.min(riskScore, 100);
    }

    private String determineRiskLevel(int riskScore) {
        if (riskScore <= 30) {
            return "LOW";
        } else if (riskScore <= 60) {
            return "MEDIUM";
        } else if (riskScore <= 80) {
            return "HIGH";
        } else {
            return "VERY_HIGH";
        }
    }

    private BigDecimal calculateRiskAdjustedRate(String loanType, int riskScore) {
        BigDecimal baseRate = getBaseInterestRate(loanType);
        
        if (riskScore <= 30) {
            return baseRate.subtract(new BigDecimal("0.02")); // 2% discount
        } else if (riskScore <= 60) {
            return baseRate; // Base rate
        } else if (riskScore <= 80) {
            return baseRate.add(new BigDecimal("0.03")); // 3% premium
        } else {
            return baseRate.add(new BigDecimal("0.05")); // 5% premium
        }
    }

    private Map<String, String> generateRiskRecommendations(int riskScore, String riskLevel) {
        Map<String, String> recommendations = new HashMap<>();
        
        if (riskScore > 70) {
            recommendations.put("collateral", "Require additional collateral or guarantor");
            recommendations.put("amount", "Consider reducing loan amount");
            recommendations.put("tenure", "Consider shorter loan tenure");
            recommendations.put("rate", "Apply higher interest rate");
        } else if (riskScore > 50) {
            recommendations.put("monitoring", "Enhanced monitoring required");
            recommendations.put("rate", "Apply standard interest rate");
        } else {
            recommendations.put("rate", "Apply preferred interest rate");
            recommendations.put("terms", "Consider flexible repayment terms");
        }
        
        return recommendations;
    }

    private BigDecimal getBaseInterestRate(String loanType) {
        switch (loanType) {
            case "PERSONAL":
                return new BigDecimal("0.15"); // 15%
            case "BUSINESS":
                return new BigDecimal("0.12"); // 12%
            case "MORTGAGE":
                return new BigDecimal("0.08"); // 8%
            case "AUTO":
                return new BigDecimal("0.10"); // 10%
            default:
                return new BigDecimal("0.15"); // 15%
        }
    }

    public Map<String, Object> getCustomerRiskProfile(UUID customerId) {
        Map<String, Object> profile = new HashMap<>();
        
        // Get external credit data
        Map<String, Object> externalCreditData = creditBureauService.getCreditReport(customerId);
        
        // Get fraud alerts
        Map<String, Object> fraudAlerts = creditBureauService.getFraudAlerts(customerId);
        
        // Calculate risk profile
        Integer creditScore = (Integer) externalCreditData.get("creditScore");
        String riskLevel = determineRiskLevel(creditScore);
        
        profile.put("customerId", customerId);
        profile.put("creditScore", creditScore);
        profile.put("riskLevel", riskLevel);
        profile.put("externalCreditData", externalCreditData);
        profile.put("fraudAlerts", fraudAlerts);
        profile.put("lastUpdated", System.currentTimeMillis());
        
        return profile;
    }

    public Map<String, Object> updateRiskFactors(UUID customerId, Map<String, Object> riskFactors) {
        Map<String, Object> result = new HashMap<>();
        
        // In a real implementation, this would update customer risk factors in the database
        // For now, we'll just return the updated factors
        
        result.put("customerId", customerId);
        result.put("updatedFactors", riskFactors);
        result.put("updatedAt", System.currentTimeMillis());
        result.put("success", true);
        
        return result;
    }

    public Map<String, Object> getPortfolioRiskSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // In a real implementation, this would calculate portfolio risk metrics
        // For now, we'll return simulated data
        
        summary.put("totalLoans", 1250);
        summary.put("totalExposure", new BigDecimal("50000000"));
        summary.put("averageRiskScore", 45);
        summary.put("highRiskLoans", 125);
        summary.put("mediumRiskLoans", 750);
        summary.put("lowRiskLoans", 375);
        summary.put("defaultRate", new BigDecimal("0.025"));
        summary.put("lastCalculated", System.currentTimeMillis());
        
        return summary;
    }
}
