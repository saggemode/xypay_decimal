package com.xypay.loan.service;

import com.xypay.loan.dto.CreditScoreRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class CreditScoringService {

    public Map<String, Object> calculateCreditScore(CreditScoreRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        int baseScore = 300; // Minimum score
        int maxScore = 850; // Maximum score
        
        // Income factor (0-200 points)
        int incomeScore = calculateIncomeScore(request.getMonthlyIncome());
        
        // Employment factor (0-150 points)
        int employmentScore = calculateEmploymentScore(request.getEmploymentStatus(), 
                                                     request.getEmploymentDurationMonths());
        
        // Debt-to-income ratio factor (0-200 points)
        int debtRatioScore = calculateDebtRatioScore(request.getMonthlyIncome(), 
                                                    request.getExistingMonthlyPayments());
        
        // Loan amount factor (0-100 points)
        int loanAmountScore = calculateLoanAmountScore(request.getRequestedLoanAmount(), 
                                                     request.getMonthlyIncome());
        
        // Calculate total score
        int totalScore = baseScore + incomeScore + employmentScore + debtRatioScore + loanAmountScore;
        
        // Ensure score is within bounds
        totalScore = Math.min(totalScore, maxScore);
        totalScore = Math.max(totalScore, baseScore);
        
        // Determine risk rating
        String riskRating = determineRiskRating(totalScore);
        
        // Determine approval recommendation
        boolean recommended = totalScore >= 650;
        
        result.put("creditScore", totalScore);
        result.put("riskRating", riskRating);
        result.put("recommended", recommended);
        result.put("incomeScore", incomeScore);
        result.put("employmentScore", employmentScore);
        result.put("debtRatioScore", debtRatioScore);
        result.put("loanAmountScore", loanAmountScore);
        result.put("maxLoanAmount", calculateMaxLoanAmount(request.getMonthlyIncome(), totalScore));
        result.put("recommendedInterestRate", calculateRecommendedInterestRate(totalScore, request.getLoanType()));
        
        return result;
    }

    private int calculateIncomeScore(BigDecimal monthlyIncome) {
        if (monthlyIncome.compareTo(new BigDecimal("50000")) < 0) {
            return 50;
        } else if (monthlyIncome.compareTo(new BigDecimal("100000")) < 0) {
            return 100;
        } else if (monthlyIncome.compareTo(new BigDecimal("200000")) < 0) {
            return 150;
        } else {
            return 200;
        }
    }

    private int calculateEmploymentScore(String employmentStatus, Integer durationMonths) {
        int score = 0;
        
        switch (employmentStatus) {
            case "EMPLOYED":
                score = 100;
                if (durationMonths >= 12) score += 50;
                break;
            case "SELF_EMPLOYED":
                score = 80;
                if (durationMonths >= 24) score += 40;
                break;
            case "RETIRED":
                score = 60;
                break;
            case "UNEMPLOYED":
                score = 0;
                break;
            default:
                score = 30;
        }
        
        return score;
    }

    private int calculateDebtRatioScore(BigDecimal monthlyIncome, BigDecimal existingPayments) {
        if (monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        BigDecimal debtRatio = existingPayments.divide(monthlyIncome, 4, BigDecimal.ROUND_HALF_UP);
        
        if (debtRatio.compareTo(new BigDecimal("0.1")) <= 0) {
            return 200;
        } else if (debtRatio.compareTo(new BigDecimal("0.2")) <= 0) {
            return 150;
        } else if (debtRatio.compareTo(new BigDecimal("0.3")) <= 0) {
            return 100;
        } else if (debtRatio.compareTo(new BigDecimal("0.4")) <= 0) {
            return 50;
        } else {
            return 0;
        }
    }

    private int calculateLoanAmountScore(BigDecimal requestedAmount, BigDecimal monthlyIncome) {
        if (requestedAmount == null || monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        BigDecimal loanToIncomeRatio = requestedAmount.divide(monthlyIncome.multiply(new BigDecimal("12")), 4, BigDecimal.ROUND_HALF_UP);
        
        if (loanToIncomeRatio.compareTo(new BigDecimal("2")) <= 0) {
            return 100;
        } else if (loanToIncomeRatio.compareTo(new BigDecimal("3")) <= 0) {
            return 75;
        } else if (loanToIncomeRatio.compareTo(new BigDecimal("4")) <= 0) {
            return 50;
        } else {
            return 25;
        }
    }

    private String determineRiskRating(int creditScore) {
        if (creditScore >= 750) {
            return "LOW";
        } else if (creditScore >= 650) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    private BigDecimal calculateMaxLoanAmount(BigDecimal monthlyIncome, int creditScore) {
        BigDecimal baseMultiplier = new BigDecimal("12"); // 12 months income
        
        if (creditScore >= 750) {
            baseMultiplier = new BigDecimal("24"); // 24 months income
        } else if (creditScore >= 650) {
            baseMultiplier = new BigDecimal("18"); // 18 months income
        }
        
        return monthlyIncome.multiply(baseMultiplier);
    }

    private BigDecimal calculateRecommendedInterestRate(int creditScore, String loanType) {
        BigDecimal baseRate = getBaseInterestRate(loanType);
        
        if (creditScore >= 750) {
            return baseRate.subtract(new BigDecimal("0.02")); // 2% discount
        } else if (creditScore >= 650) {
            return baseRate; // Base rate
        } else {
            return baseRate.add(new BigDecimal("0.03")); // 3% premium
        }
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
}
