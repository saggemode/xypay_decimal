package com.xypay.treasury.service;

import com.xypay.treasury.domain.LiquidityPosition;
import com.xypay.treasury.dto.LiquidityAnalysisRequest;
import com.xypay.treasury.repository.CashFlowRepository;
import com.xypay.treasury.repository.LiquidityPositionRepository;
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
public class LiquidityMonitoringService {

    @Autowired
    private LiquidityPositionRepository liquidityPositionRepository;

    @Autowired
    private CashFlowRepository cashFlowRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> calculateLiquidityPosition(String currency, LocalDate positionDate) {
        // Get existing position or create new one
        LiquidityPosition position = liquidityPositionRepository.findByCurrencyAndPositionDate(currency, positionDate);
        if (position == null) {
            position = new LiquidityPosition();
            position.setCurrency(currency);
            position.setPositionDate(positionDate);
        }

        // Calculate opening balance (previous day's closing balance)
        LiquidityPosition previousPosition = liquidityPositionRepository.findTopByCurrencyOrderByPositionDateDesc(currency);
        BigDecimal openingBalance = previousPosition != null ? previousPosition.getClosingBalance() : BigDecimal.ZERO;
        position.setOpeningBalance(openingBalance);

        // Calculate inflows and outflows for the day
        BigDecimal totalInflows = cashFlowRepository.getTotalAmountByCurrencyAndFlowTypeAndDateRange(
            currency, "INFLOW", positionDate, positionDate);
        BigDecimal totalOutflows = cashFlowRepository.getTotalAmountByCurrencyAndFlowTypeAndDateRange(
            currency, "OUTFLOW", positionDate, positionDate);

        if (totalInflows == null) totalInflows = BigDecimal.ZERO;
        if (totalOutflows == null) totalOutflows = BigDecimal.ZERO;

        position.setTotalInflows(totalInflows);
        position.setTotalOutflows(totalOutflows);
        position.setNetPosition(totalInflows.subtract(totalOutflows));

        // Calculate closing balance
        BigDecimal closingBalance = openingBalance.add(position.getNetPosition());
        position.setClosingBalance(closingBalance);

        // Calculate liquidity metrics
        calculateLiquidityMetrics(position);

        position = liquidityPositionRepository.save(position);

        // Publish liquidity event
        publishLiquidityEvent("LIQUIDITY_POSITION_CALCULATED", position);

        Map<String, Object> result = new HashMap<>();
        result.put("positionId", position.getId());
        result.put("currency", currency);
        result.put("positionDate", positionDate);
        result.put("closingBalance", closingBalance);
        result.put("liquidityRiskLevel", position.getLiquidityRiskLevel());
        return result;
    }

    public Map<String, Object> performLiquidityAnalysis(LiquidityAnalysisRequest request) {
        LocalDate fromDate = request.getFromDate();
        LocalDate toDate = request.getToDate();
        String currency = request.getCurrency();

        List<LiquidityPosition> positions = liquidityPositionRepository.findByCurrencyAndPositionDateBetween(
            currency, fromDate, toDate);

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("currency", currency);
        analysis.put("analysisPeriod", fromDate + " to " + toDate);
        analysis.put("analysisType", request.getAnalysisType());

        // Calculate average liquidity metrics
        if (!positions.isEmpty()) {
            BigDecimal avgLiquidityRatio = positions.stream()
                .filter(p -> p.getLiquidityRatio() != null)
                .map(LiquidityPosition::getLiquidityRatio)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(positions.size()), 4, BigDecimal.ROUND_HALF_UP);

            BigDecimal avgClosingBalance = positions.stream()
                .map(LiquidityPosition::getClosingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(positions.size()), 2, BigDecimal.ROUND_HALF_UP);

            analysis.put("averageLiquidityRatio", avgLiquidityRatio);
            analysis.put("averageClosingBalance", avgClosingBalance);
            analysis.put("positionCount", positions.size());
        }

        // Perform stress test if requested
        if (request.getIncludeStressTest()) {
            Map<String, Object> stressTest = performStressTest(currency, request.getStressTestScenario());
            analysis.put("stressTest", stressTest);
        }

        // Include regulatory requirements if requested
        if (request.getIncludeRegulatoryRequirements()) {
            Map<String, Object> regulatoryRequirements = getRegulatoryRequirements(currency);
            analysis.put("regulatoryRequirements", regulatoryRequirements);
        }

        // Include internal requirements if requested
        if (request.getIncludeInternalRequirements()) {
            Map<String, Object> internalRequirements = getInternalRequirements(currency);
            analysis.put("internalRequirements", internalRequirements);
        }

        analysis.put("generatedAt", LocalDateTime.now());
        return analysis;
    }

    public Map<String, Object> getLiquidityDashboard(String currency) {
        LiquidityPosition latestPosition = liquidityPositionRepository.findTopByCurrencyOrderByPositionDateDesc(currency);
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("currency", currency);
        dashboard.put("lastUpdated", LocalDateTime.now());

        if (latestPosition != null) {
            dashboard.put("currentBalance", latestPosition.getClosingBalance());
            dashboard.put("liquidityRatio", latestPosition.getLiquidityRatio());
            dashboard.put("riskLevel", latestPosition.getLiquidityRiskLevel());
            dashboard.put("availableLiquidity", latestPosition.getAvailableLiquidity());
            dashboard.put("excessLiquidity", latestPosition.getExcessLiquidity());
        }

        // Get historical trend (last 30 days)
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        List<LiquidityPosition> historicalPositions = liquidityPositionRepository.findByCurrencyAndPositionDateBetween(
            currency, startDate, endDate);

        Map<LocalDate, BigDecimal> balanceTrend = new HashMap<>();
        for (LiquidityPosition position : historicalPositions) {
            balanceTrend.put(position.getPositionDate(), position.getClosingBalance());
        }
        dashboard.put("balanceTrend", balanceTrend);

        return dashboard;
    }

    public Map<String, Object> getLiquidityAlerts(String currency) {
        List<LiquidityPosition> highRiskPositions = liquidityPositionRepository.findByRiskLevelAndDateFrom(
            "HIGH", LocalDate.now().minusDays(7));

        List<LiquidityPosition> criticalRiskPositions = liquidityPositionRepository.findByRiskLevelAndDateFrom(
            "CRITICAL", LocalDate.now().minusDays(7));

        Map<String, Object> alerts = new HashMap<>();
        alerts.put("currency", currency);
        alerts.put("highRiskCount", highRiskPositions.size());
        alerts.put("criticalRiskCount", criticalRiskPositions.size());
        alerts.put("highRiskPositions", highRiskPositions);
        alerts.put("criticalRiskPositions", criticalRiskPositions);
        alerts.put("generatedAt", LocalDateTime.now());

        return alerts;
    }

    private void calculateLiquidityMetrics(LiquidityPosition position) {
        BigDecimal closingBalance = position.getClosingBalance();
        
        // Set available liquidity (assume 100% of balance is available for now)
        position.setAvailableLiquidity(closingBalance);
        
        // Set committed liquidity (placeholder - would come from committed transactions)
        position.setCommittedLiquidity(BigDecimal.ZERO);
        
        // Calculate liquidity ratio (available / required)
        BigDecimal minimumRequired = new BigDecimal("1000000"); // Placeholder minimum
        position.setMinimumRequired(minimumRequired);
        
        if (minimumRequired.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal liquidityRatio = closingBalance.divide(minimumRequired, 4, BigDecimal.ROUND_HALF_UP);
            position.setLiquidityRatio(liquidityRatio);
        } else {
            position.setLiquidityRatio(BigDecimal.ZERO);
        }
        
        // Calculate excess liquidity
        BigDecimal excessLiquidity = closingBalance.subtract(minimumRequired);
        position.setExcessLiquidity(excessLiquidity);
        
        // Determine risk level
        String riskLevel = determineLiquidityRiskLevel(position);
        position.setLiquidityRiskLevel(riskLevel);
    }

    private String determineLiquidityRiskLevel(LiquidityPosition position) {
        BigDecimal liquidityRatio = position.getLiquidityRatio();
        
        if (liquidityRatio.compareTo(new BigDecimal("2.0")) >= 0) {
            return "LOW";
        } else if (liquidityRatio.compareTo(new BigDecimal("1.5")) >= 0) {
            return "MEDIUM";
        } else if (liquidityRatio.compareTo(new BigDecimal("1.0")) >= 0) {
            return "HIGH";
        } else {
            return "CRITICAL";
        }
    }

    private Map<String, Object> performStressTest(String currency, String scenario) {
        Map<String, Object> stressTest = new HashMap<>();
        stressTest.put("currency", currency);
        stressTest.put("scenario", scenario);
        
        // Simulate stress test results based on scenario
        BigDecimal stressFactor = switch (scenario) {
            case "MILD" -> new BigDecimal("0.1");
            case "MODERATE" -> new BigDecimal("0.25");
            case "SEVERE" -> new BigDecimal("0.5");
            case "EXTREME" -> new BigDecimal("0.75");
            default -> new BigDecimal("0.1");
        };
        
        LiquidityPosition latestPosition = liquidityPositionRepository.findTopByCurrencyOrderByPositionDateDesc(currency);
        if (latestPosition != null) {
            BigDecimal stressedBalance = latestPosition.getClosingBalance().multiply(
                BigDecimal.ONE.subtract(stressFactor));
            stressTest.put("stressedBalance", stressedBalance);
            stressTest.put("stressFactor", stressFactor);
            stressTest.put("result", stressedBalance.compareTo(latestPosition.getMinimumRequired()) >= 0 ? "PASS" : "FAIL");
        }
        
        return stressTest;
    }

    private Map<String, Object> getRegulatoryRequirements(String currency) {
        Map<String, Object> requirements = new HashMap<>();
        requirements.put("currency", currency);
        requirements.put("minimumLiquidityRatio", new BigDecimal("1.0"));
        requirements.put("regulatoryCapital", new BigDecimal("5000000"));
        requirements.put("liquidityCoverageRatio", new BigDecimal("1.0"));
        return requirements;
    }

    private Map<String, Object> getInternalRequirements(String currency) {
        Map<String, Object> requirements = new HashMap<>();
        requirements.put("currency", currency);
        requirements.put("minimumBalance", new BigDecimal("1000000"));
        requirements.put("targetLiquidityRatio", new BigDecimal("2.0"));
        requirements.put("maximumUtilization", new BigDecimal("0.8"));
        return requirements;
    }

    private void publishLiquidityEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");
            event.put("service", "liquidity-monitoring-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish liquidity event: " + e.getMessage());
        }
    }
}
