package com.xypay.treasury.service;

import com.xypay.treasury.domain.RiskMetrics;
import com.xypay.treasury.dto.RiskAnalysisRequest;
import com.xypay.treasury.repository.RiskMetricsRepository;
import com.xypay.treasury.repository.InvestmentRepository;
import com.xypay.treasury.repository.DepositRepository;
import com.xypay.treasury.repository.FXTradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class RiskMonitoringService {

    @Autowired
    private RiskMetricsRepository riskMetricsRepository;

    @Autowired
    private InvestmentRepository investmentRepository;

    @Autowired
    private DepositRepository depositRepository;

    @Autowired
    private FXTradeRepository fxTradeRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> calculateRiskMetrics(String currency, LocalDate calculationDate) {
        RiskMetrics riskMetrics = new RiskMetrics();
        riskMetrics.setCurrency(currency);
        riskMetrics.setCalculationDate(calculationDate);

        // Calculate various risk components
        calculateCreditRisk(riskMetrics, currency);
        calculateMarketRisk(riskMetrics, currency);
        calculateOperationalRisk(riskMetrics, currency);
        calculateLiquidityRisk(riskMetrics, currency);
        calculateConcentrationRisk(riskMetrics, currency);
        calculateCurrencyRisk(riskMetrics, currency);
        calculateInterestRateRisk(riskMetrics, currency);

        // Calculate total exposure
        BigDecimal totalExposure = riskMetrics.getCreditRisk()
            .add(riskMetrics.getMarketRisk())
            .add(riskMetrics.getOperationalRisk())
            .add(riskMetrics.getLiquidityRisk());
        riskMetrics.setTotalExposure(totalExposure);

        // Calculate overall risk rating
        String overallRating = calculateOverallRiskRating(riskMetrics);
        riskMetrics.setOverallRiskRating(overallRating);

        // Calculate VaR and other risk metrics
        calculateVaR(riskMetrics, currency);
        calculateStressTest(riskMetrics, currency);

        riskMetrics = riskMetricsRepository.save(riskMetrics);

        // Publish risk event
        publishRiskEvent("RISK_METRICS_CALCULATED", riskMetrics);

        Map<String, Object> result = new HashMap<>();
        result.put("riskMetricsId", riskMetrics.getId());
        result.put("currency", currency);
        result.put("calculationDate", calculationDate);
        result.put("overallRiskRating", overallRating);
        result.put("totalExposure", totalExposure);
        return result;
    }

    public Map<String, Object> performRiskAnalysis(RiskAnalysisRequest request) {
        String currency = request.getCurrency();
        LocalDate fromDate = request.getFromDate();
        LocalDate toDate = request.getToDate();

        List<RiskMetrics> riskMetrics = riskMetricsRepository.findByCurrencyAndCalculationDateBetween(
            currency, fromDate, toDate);

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("currency", currency);
        analysis.put("analysisPeriod", fromDate + " to " + toDate);
        analysis.put("riskType", request.getRiskType());

        if (!riskMetrics.isEmpty()) {
            // Calculate average risk metrics
            BigDecimal avgCreditRisk = calculateAverageRisk(riskMetrics, RiskMetrics::getCreditRisk);
            BigDecimal avgMarketRisk = calculateAverageRisk(riskMetrics, RiskMetrics::getMarketRisk);
            BigDecimal avgOperationalRisk = calculateAverageRisk(riskMetrics, RiskMetrics::getOperationalRisk);
            BigDecimal avgLiquidityRisk = calculateAverageRisk(riskMetrics, RiskMetrics::getLiquidityRisk);

            analysis.put("averageCreditRisk", avgCreditRisk);
            analysis.put("averageMarketRisk", avgMarketRisk);
            analysis.put("averageOperationalRisk", avgOperationalRisk);
            analysis.put("averageLiquidityRisk", avgLiquidityRisk);
            analysis.put("metricCount", riskMetrics.size());
        }

        // Perform VaR analysis if requested
        if (request.getIncludeVaR()) {
            Map<String, Object> varAnalysis = performVaRAnalysis(currency, request.getConfidenceLevel(), request.getTimeHorizonDays());
            analysis.put("varAnalysis", varAnalysis);
        }

        // Perform Expected Shortfall analysis if requested
        if (request.getIncludeExpectedShortfall()) {
            Map<String, Object> esAnalysis = performExpectedShortfallAnalysis(currency);
            analysis.put("expectedShortfallAnalysis", esAnalysis);
        }

        // Perform stress test if requested
        if (request.getIncludeStressTest()) {
            Map<String, Object> stressTest = performStressTestAnalysis(currency, request.getStressTestScenario());
            analysis.put("stressTest", stressTest);
        }

        // Perform correlation analysis if requested
        if (request.getIncludeCorrelationAnalysis()) {
            Map<String, Object> correlationAnalysis = performCorrelationAnalysis(currency);
            analysis.put("correlationAnalysis", correlationAnalysis);
        }

        analysis.put("generatedAt", LocalDateTime.now());
        return analysis;
    }

    public Map<String, Object> getRiskDashboard(String currency) {
        RiskMetrics latestMetrics = riskMetricsRepository.findTopByCurrencyOrderByCalculationDateDesc(currency);
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("currency", currency);
        dashboard.put("lastUpdated", LocalDateTime.now());

        if (latestMetrics != null) {
            dashboard.put("overallRiskRating", latestMetrics.getOverallRiskRating());
            dashboard.put("totalExposure", latestMetrics.getTotalExposure());
            dashboard.put("creditRisk", latestMetrics.getCreditRisk());
            dashboard.put("marketRisk", latestMetrics.getMarketRisk());
            dashboard.put("operationalRisk", latestMetrics.getOperationalRisk());
            dashboard.put("liquidityRisk", latestMetrics.getLiquidityRisk());
            dashboard.put("var95Percent", latestMetrics.getVar95Percent());
            dashboard.put("var99Percent", latestMetrics.getVar99Percent());
        }

        // Get risk trend (last 30 days)
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        List<RiskMetrics> historicalMetrics = riskMetricsRepository.findByCurrencyAndCalculationDateBetween(
            currency, startDate, endDate);

        Map<LocalDate, String> riskTrend = new HashMap<>();
        for (RiskMetrics metrics : historicalMetrics) {
            riskTrend.put(metrics.getCalculationDate(), metrics.getOverallRiskRating());
        }
        dashboard.put("riskTrend", riskTrend);

        return dashboard;
    }

    public Map<String, Object> getRiskAlerts(String currency) {
        List<RiskMetrics> highRiskMetrics = riskMetricsRepository.findByRiskRatingAndDateFrom(
            "HIGH", LocalDate.now().minusDays(7));
        List<RiskMetrics> criticalRiskMetrics = riskMetricsRepository.findByRiskRatingAndDateFrom(
            "CRITICAL", LocalDate.now().minusDays(7));

        Map<String, Object> alerts = new HashMap<>();
        alerts.put("currency", currency);
        alerts.put("highRiskCount", highRiskMetrics.size());
        alerts.put("criticalRiskCount", criticalRiskMetrics.size());
        alerts.put("highRiskMetrics", highRiskMetrics);
        alerts.put("criticalRiskMetrics", criticalRiskMetrics);
        alerts.put("generatedAt", LocalDateTime.now());

        return alerts;
    }

    private void calculateCreditRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate credit risk based on investments and deposits
        BigDecimal investmentCreditRisk = investmentRepository.getTotalValueByCurrencyAndStatus(currency, "ACTIVE");
        BigDecimal depositCreditRisk = depositRepository.getTotalBalanceByCurrencyAndStatus(currency, "ACTIVE");
        
        if (investmentCreditRisk == null) investmentCreditRisk = BigDecimal.ZERO;
        if (depositCreditRisk == null) depositCreditRisk = BigDecimal.ZERO;
        
        // Apply risk weights (simplified)
        BigDecimal creditRisk = investmentCreditRisk.multiply(new BigDecimal("0.1"))
            .add(depositCreditRisk.multiply(new BigDecimal("0.05")));
        
        riskMetrics.setCreditRisk(creditRisk);
    }

    private void calculateMarketRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate market risk based on FX trades and investments
        BigDecimal fxMarketRisk = fxTradeRepository.getTotalBaseAmountByCurrencyAndStatus(currency, "SETTLED");
        BigDecimal investmentMarketRisk = investmentRepository.getTotalValueByCurrencyAndStatus(currency, "ACTIVE");
        
        if (fxMarketRisk == null) fxMarketRisk = BigDecimal.ZERO;
        if (investmentMarketRisk == null) investmentMarketRisk = BigDecimal.ZERO;
        
        // Apply volatility factors (simplified)
        BigDecimal marketRisk = fxMarketRisk.multiply(new BigDecimal("0.15"))
            .add(investmentMarketRisk.multiply(new BigDecimal("0.08")));
        
        riskMetrics.setMarketRisk(marketRisk);
    }

    private void calculateOperationalRisk(RiskMetrics riskMetrics, String currency) {
        // Simplified operational risk calculation
        BigDecimal operationalRisk = new BigDecimal("100000"); // Base operational risk
        riskMetrics.setOperationalRisk(operationalRisk);
    }

    private void calculateLiquidityRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate liquidity risk based on available vs required liquidity
        BigDecimal liquidityRisk = new BigDecimal("50000"); // Simplified calculation
        riskMetrics.setLiquidityRisk(liquidityRisk);
    }

    private void calculateConcentrationRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate concentration risk based on largest exposures
        BigDecimal concentrationRisk = new BigDecimal("25000"); // Simplified calculation
        riskMetrics.setConcentrationRisk(concentrationRisk);
    }

    private void calculateCurrencyRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate currency risk based on FX exposure
        BigDecimal currencyRisk = new BigDecimal("30000"); // Simplified calculation
        riskMetrics.setCurrencyRisk(currencyRisk);
    }

    private void calculateInterestRateRisk(RiskMetrics riskMetrics, String currency) {
        // Calculate interest rate risk based on fixed income investments
        BigDecimal interestRateRisk = new BigDecimal("20000"); // Simplified calculation
        riskMetrics.setInterestRateRisk(interestRateRisk);
    }

    private String calculateOverallRiskRating(RiskMetrics riskMetrics) {
        BigDecimal totalRisk = riskMetrics.getTotalExposure();
        
        if (totalRisk.compareTo(new BigDecimal("1000000")) <= 0) {
            return "LOW";
        } else if (totalRisk.compareTo(new BigDecimal("5000000")) <= 0) {
            return "MEDIUM";
        } else if (totalRisk.compareTo(new BigDecimal("10000000")) <= 0) {
            return "HIGH";
        } else {
            return "CRITICAL";
        }
    }

    private void calculateVaR(RiskMetrics riskMetrics, String currency) {
        // Simplified VaR calculation
        BigDecimal var95 = riskMetrics.getTotalExposure().multiply(new BigDecimal("0.05"));
        BigDecimal var99 = riskMetrics.getTotalExposure().multiply(new BigDecimal("0.01"));
        
        riskMetrics.setVar95Percent(var95);
        riskMetrics.setVar99Percent(var99);
    }

    private void calculateStressTest(RiskMetrics riskMetrics, String currency) {
        // Simplified stress test calculation
        BigDecimal stressTestLoss = riskMetrics.getTotalExposure().multiply(new BigDecimal("0.2"));
        riskMetrics.setStressTestLoss(stressTestLoss);
    }

    private BigDecimal calculateAverageRisk(List<RiskMetrics> riskMetrics, java.util.function.Function<RiskMetrics, BigDecimal> riskExtractor) {
        return riskMetrics.stream()
            .map(riskExtractor)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(riskMetrics.size()), 2, BigDecimal.ROUND_HALF_UP);
    }

    private Map<String, Object> performVaRAnalysis(String currency, BigDecimal confidenceLevel, Integer timeHorizonDays) {
        Map<String, Object> varAnalysis = new HashMap<>();
        varAnalysis.put("currency", currency);
        varAnalysis.put("confidenceLevel", confidenceLevel);
        varAnalysis.put("timeHorizonDays", timeHorizonDays);
        
        // Simplified VaR calculation
        BigDecimal varAmount = new BigDecimal("100000").multiply(confidenceLevel);
        varAnalysis.put("varAmount", varAmount);
        
        return varAnalysis;
    }

    private Map<String, Object> performExpectedShortfallAnalysis(String currency) {
        Map<String, Object> esAnalysis = new HashMap<>();
        esAnalysis.put("currency", currency);
        esAnalysis.put("expectedShortfall", new BigDecimal("150000"));
        return esAnalysis;
    }

    private Map<String, Object> performStressTestAnalysis(String currency, String scenario) {
        Map<String, Object> stressTest = new HashMap<>();
        stressTest.put("currency", currency);
        stressTest.put("scenario", scenario);
        
        BigDecimal stressFactor = switch (scenario) {
            case "MILD" -> new BigDecimal("0.1");
            case "MODERATE" -> new BigDecimal("0.25");
            case "SEVERE" -> new BigDecimal("0.5");
            case "EXTREME" -> new BigDecimal("0.75");
            default -> new BigDecimal("0.1");
        };
        
        BigDecimal stressLoss = new BigDecimal("1000000").multiply(stressFactor);
        stressTest.put("stressLoss", stressLoss);
        stressTest.put("stressFactor", stressFactor);
        
        return stressTest;
    }

    private Map<String, Object> performCorrelationAnalysis(String currency) {
        Map<String, Object> correlationAnalysis = new HashMap<>();
        correlationAnalysis.put("currency", currency);
        correlationAnalysis.put("correlationMatrix", "{}"); // Placeholder
        correlationAnalysis.put("covarianceMatrix", "{}"); // Placeholder
        return correlationAnalysis;
    }

    private void publishRiskEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "risk-monitoring-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish risk event: " + e.getMessage());
        }
    }
}
