package com.xypay.treasury.controller;

import com.xypay.treasury.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/treasury/dashboard")
@CrossOrigin(origins = "*")
public class TreasuryDashboardController {

    @Autowired
    private TreasuryService treasuryService;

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

    @GetMapping("/comprehensive")
    public ResponseEntity<?> getComprehensiveDashboard(@RequestParam String currency) {
        try {
            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("currency", currency);
            dashboard.put("generatedAt", java.time.LocalDateTime.now());

            // Get treasury overview
            Map<String, Object> treasuryOverview = treasuryService.getTreasuryDashboard();
            dashboard.put("treasuryOverview", treasuryOverview);

            // Get cash flow summary
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(30);
            Map<String, Object> cashFlowSummary = cashFlowService.getCashFlowSummary(currency, startDate, endDate);
            dashboard.put("cashFlowSummary", cashFlowSummary);

            // Get settlement summary
            Map<String, Object> settlementSummary = bankSettlementService.getSettlementSummary(currency, startDate, endDate);
            dashboard.put("settlementSummary", settlementSummary);

            // Get investment summary
            Map<String, Object> investmentSummary = investmentService.getInvestmentSummary(currency);
            dashboard.put("investmentSummary", investmentSummary);

            // Get deposit summary
            Map<String, Object> depositSummary = depositService.getDepositSummary(currency);
            dashboard.put("depositSummary", depositSummary);

            // Get FX trading summary
            Map<String, Object> fxTradingSummary = fxTradingService.getTradingSummary(currency, startDate, endDate);
            dashboard.put("fxTradingSummary", fxTradingSummary);

            // Get liquidity dashboard
            Map<String, Object> liquidityDashboard = liquidityMonitoringService.getLiquidityDashboard(currency);
            dashboard.put("liquidityDashboard", liquidityDashboard);

            // Get risk dashboard
            Map<String, Object> riskDashboard = riskMonitoringService.getRiskDashboard(currency);
            dashboard.put("riskDashboard", riskDashboard);

            // Get alerts
            Map<String, Object> liquidityAlerts = liquidityMonitoringService.getLiquidityAlerts(currency);
            Map<String, Object> riskAlerts = riskMonitoringService.getRiskAlerts(currency);
            dashboard.put("liquidityAlerts", liquidityAlerts);
            dashboard.put("riskAlerts", riskAlerts);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "dashboard", dashboard
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/executive-summary")
    public ResponseEntity<?> getExecutiveSummary(@RequestParam String currency) {
        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("currency", currency);
            summary.put("generatedAt", java.time.LocalDateTime.now());

            // Key metrics
            Map<String, Object> cashFlowSummary = cashFlowService.getCashFlowSummary(currency, 
                LocalDate.now().minusDays(30), LocalDate.now());
            Map<String, Object> investmentSummary = investmentService.getInvestmentSummary(currency);
            Map<String, Object> depositSummary = depositService.getDepositSummary(currency);
            Map<String, Object> liquidityDashboard = liquidityMonitoringService.getLiquidityDashboard(currency);
            Map<String, Object> riskDashboard = riskMonitoringService.getRiskDashboard(currency);

            summary.put("totalCashFlow", cashFlowSummary.get("netFlow"));
            summary.put("totalInvestments", investmentSummary.get("totalValue"));
            summary.put("totalDeposits", depositSummary.get("totalBalance"));
            summary.put("currentLiquidity", liquidityDashboard.get("currentBalance"));
            summary.put("riskLevel", riskDashboard.get("overallRiskRating"));

            // Performance indicators
            Map<String, Object> performance = new HashMap<>();
            performance.put("liquidityRatio", liquidityDashboard.get("liquidityRatio"));
            performance.put("riskRating", riskDashboard.get("overallRiskRating"));
            performance.put("cashFlowTrend", "POSITIVE"); // Simplified
            performance.put("investmentReturns", "STABLE"); // Simplified
            summary.put("performance", performance);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "executiveSummary", summary
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/real-time-metrics")
    public ResponseEntity<?> getRealTimeMetrics(@RequestParam String currency) {
        try {
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("currency", currency);
            metrics.put("timestamp", java.time.LocalDateTime.now());

            // Real-time liquidity position
            Map<String, Object> liquidityPosition = liquidityMonitoringService.calculateLiquidityPosition(currency, LocalDate.now());
            metrics.put("liquidityPosition", liquidityPosition);

            // Real-time risk metrics
            Map<String, Object> riskMetrics = riskMonitoringService.calculateRiskMetrics(currency, LocalDate.now());
            metrics.put("riskMetrics", riskMetrics);

            // Pending settlements
            Map<String, Object> pendingSettlements = bankSettlementService.getPendingSettlements();
            metrics.put("pendingSettlements", pendingSettlements);

            // Active positions
            Map<String, Object> activeInvestments = investmentService.getInvestmentSummary(currency);
            Map<String, Object> activeDeposits = depositService.getDepositSummary(currency);
            metrics.put("activeInvestments", activeInvestments);
            metrics.put("activeDeposits", activeDeposits);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "realTimeMetrics", metrics
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "Treasury Dashboard Service is healthy"));
    }
}
