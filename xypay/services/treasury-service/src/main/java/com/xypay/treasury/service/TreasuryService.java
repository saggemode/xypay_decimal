package com.xypay.treasury.service;

import com.xypay.treasury.dto.LiquidityRequest;
import com.xypay.treasury.dto.TreasuryPositionRequest;
import com.xypay.treasury.domain.TreasuryPosition;
import com.xypay.treasury.repository.TreasuryPositionRepository;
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
public class TreasuryService {

    @Autowired
    private TreasuryPositionRepository treasuryPositionRepository;

    @Autowired
    private CashFlowService cashFlowService;

    @Autowired
    private BankSettlementService bankSettlementService;

    @Autowired
    private InvestmentService investmentService;

    @Autowired
    private DepositService depositService;

    @Autowired
    private FXTradingService fxTradingService;

    @Autowired
    private LiquidityMonitoringService liquidityMonitoringService;

    @Autowired
    private RiskMonitoringService riskMonitoringService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> calculateLiquidity(LiquidityRequest request) {
        // Simulate liquidity calculation
        Map<String, Object> result = new HashMap<>();
        result.put("currency", request.getCurrency());
        result.put("availableLiquidity", new BigDecimal("1000000.00"));
        result.put("requiredLiquidity", request.getAmount());
        result.put("liquidityRatio", new BigDecimal("2.5"));
        result.put("riskLevel", "LOW");
        result.put("calculatedAt", LocalDateTime.now());

        // Publish liquidity calculation event
        publishTreasuryEvent("LIQUIDITY_CALCULATED", result);

        return result;
    }

    public Map<String, Object> createPosition(TreasuryPositionRequest request) {
        TreasuryPosition position = new TreasuryPosition();
        position.setCurrency(request.getCurrency());
        position.setAmount(request.getAmount());
        position.setPositionType(request.getPositionType());
        position.setValueDate(request.getValueDate());
        position.setDescription(request.getDescription());
        position.setRiskRating(request.getRiskRating());
        position.setCreatedAt(LocalDateTime.now());

        position = treasuryPositionRepository.save(position);

        // Publish position created event
        publishTreasuryEvent("POSITION_CREATED", position);

        Map<String, Object> result = new HashMap<>();
        result.put("positionId", position.getId());
        return result;
    }

    public List<TreasuryPosition> getAllPositions() {
        return treasuryPositionRepository.findAll();
    }

    public TreasuryPosition getPosition(UUID positionId) {
        return treasuryPositionRepository.findById(positionId)
                .orElseThrow(() -> new RuntimeException("Treasury position not found"));
    }

    public Map<String, Object> calculateRiskMetrics() {
        // Simulate risk calculation
        Map<String, Object> riskMetrics = new HashMap<>();
        riskMetrics.put("totalExposure", new BigDecimal("5000000.00"));
        riskMetrics.put("creditRisk", new BigDecimal("2.1"));
        riskMetrics.put("marketRisk", new BigDecimal("1.8"));
        riskMetrics.put("operationalRisk", new BigDecimal("1.2"));
        riskMetrics.put("overallRiskRating", "MEDIUM");
        riskMetrics.put("calculatedAt", LocalDateTime.now());

        // Publish risk calculation event
        publishTreasuryEvent("RISK_CALCULATED", riskMetrics);

        return riskMetrics;
    }

    public Map<String, Object> getTreasuryDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get position summary
        List<TreasuryPosition> positions = getAllPositions();
        BigDecimal totalPositions = positions.stream()
                .map(TreasuryPosition::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dashboard.put("totalPositions", totalPositions);
        dashboard.put("positionCount", positions.size());
        dashboard.put("currencies", positions.stream()
                .map(TreasuryPosition::getCurrency)
                .distinct()
                .toList());
        
        // Add liquidity metrics
        Map<String, Object> liquidity = calculateLiquidity(new LiquidityRequest());
        dashboard.put("liquidity", liquidity);
        
        // Add risk metrics
        Map<String, Object> risk = calculateRiskMetrics();
        dashboard.put("risk", risk);
        
        dashboard.put("lastUpdated", LocalDateTime.now());

        return dashboard;
    }

    public Map<String, Object> getComprehensiveTreasuryOverview(String currency) {
        Map<String, Object> overview = new HashMap<>();
        overview.put("currency", currency);
        overview.put("generatedAt", LocalDateTime.now());

        // Cash Flow Analysis
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        Map<String, Object> cashFlowSummary = cashFlowService.getCashFlowSummary(currency, startDate, endDate);
        overview.put("cashFlow", cashFlowSummary);

        // Investment Portfolio
        Map<String, Object> investmentSummary = investmentService.getInvestmentSummary(currency);
        overview.put("investments", investmentSummary);

        // Deposit Portfolio
        Map<String, Object> depositSummary = depositService.getDepositSummary(currency);
        overview.put("deposits", depositSummary);

        // FX Trading Activity
        Map<String, Object> fxTradingSummary = fxTradingService.getTradingSummary(currency, startDate, endDate);
        overview.put("fxTrading", fxTradingSummary);

        // Bank Settlement Activity
        Map<String, Object> settlementSummary = bankSettlementService.getSettlementSummary(currency, startDate, endDate);
        overview.put("settlements", settlementSummary);

        // Liquidity Position
        Map<String, Object> liquidityPosition = liquidityMonitoringService.calculateLiquidityPosition(currency, LocalDate.now());
        overview.put("liquidityPosition", liquidityPosition);

        // Risk Metrics
        Map<String, Object> riskMetrics = riskMonitoringService.calculateRiskMetrics(currency, LocalDate.now());
        overview.put("riskMetrics", riskMetrics);

        return overview;
    }

    public Map<String, Object> getTreasuryPerformanceMetrics(String currency, LocalDate fromDate, LocalDate toDate) {
        Map<String, Object> performance = new HashMap<>();
        performance.put("currency", currency);
        performance.put("period", fromDate + " to " + toDate);
        performance.put("generatedAt", LocalDateTime.now());

        // Investment Returns
        Map<String, Object> investmentReturns = investmentService.calculateInvestmentReturns(currency, fromDate, toDate);
        performance.put("investmentReturns", investmentReturns);

        // FX Trading P&L
        Map<String, Object> fxPnL = fxTradingService.calculatePnL(currency, fromDate, toDate);
        performance.put("fxPnL", fxPnL);

        // Cash Flow Performance
        Map<String, Object> cashFlowPerformance = cashFlowService.getCashFlowSummary(currency, fromDate, toDate);
        performance.put("cashFlowPerformance", cashFlowPerformance);

        // Risk-Adjusted Returns
        Map<String, Object> riskAnalysis = riskMonitoringService.performRiskAnalysis(
            new com.xypay.treasury.dto.RiskAnalysisRequest());
        performance.put("riskAdjustedReturns", riskAnalysis);

        return performance;
    }

    public Map<String, Object> getTreasuryAlerts(String currency) {
        Map<String, Object> alerts = new HashMap<>();
        alerts.put("currency", currency);
        alerts.put("generatedAt", LocalDateTime.now());

        // Liquidity Alerts
        Map<String, Object> liquidityAlerts = liquidityMonitoringService.getLiquidityAlerts(currency);
        alerts.put("liquidityAlerts", liquidityAlerts);

        // Risk Alerts
        Map<String, Object> riskAlerts = riskMonitoringService.getRiskAlerts(currency);
        alerts.put("riskAlerts", riskAlerts);

        // Pending Settlements
        Map<String, Object> pendingSettlements = bankSettlementService.getPendingSettlements();
        alerts.put("pendingSettlements", pendingSettlements);

        // Maturity Alerts
        LocalDate nextWeek = LocalDate.now().plusDays(7);
        List<com.xypay.treasury.domain.Investment> maturingInvestments = investmentService.getInvestmentsMaturingBetween(LocalDate.now(), nextWeek);
        List<com.xypay.treasury.domain.Deposit> maturingDeposits = depositService.getDepositsMaturingBetween(LocalDate.now(), nextWeek);
        
        alerts.put("maturingInvestments", maturingInvestments);
        alerts.put("maturingDeposits", maturingDeposits);

        return alerts;
    }

    public Map<String, Object> getRegulatoryReporting(String currency) {
        Map<String, Object> reporting = new HashMap<>();
        reporting.put("currency", currency);
        reporting.put("reportingDate", LocalDate.now());
        reporting.put("generatedAt", LocalDateTime.now());

        // Liquidity Coverage Ratio
        Map<String, Object> liquidityDashboard = liquidityMonitoringService.getLiquidityDashboard(currency);
        reporting.put("liquidityCoverageRatio", liquidityDashboard.get("liquidityRatio"));

        // Risk Metrics
        Map<String, Object> riskDashboard = riskMonitoringService.getRiskDashboard(currency);
        reporting.put("riskMetrics", riskDashboard);

        // Capital Adequacy
        Map<String, Object> investmentSummary = investmentService.getInvestmentSummary(currency);
        Map<String, Object> depositSummary = depositService.getDepositSummary(currency);
        
        BigDecimal totalAssets = ((BigDecimal) investmentSummary.get("totalValue")).add((BigDecimal) depositSummary.get("totalBalance"));
        reporting.put("totalAssets", totalAssets);
        reporting.put("capitalAdequacyRatio", "12.5%"); // Simplified calculation

        return reporting;
    }

    private void publishTreasuryEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "treasury-service");

            kafkaTemplate.send("treasury-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish treasury event: " + e.getMessage());
        }
    }
}
