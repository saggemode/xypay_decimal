package com.xypay.treasury.controller;

import com.xypay.treasury.dto.RiskAnalysisRequest;
import com.xypay.treasury.service.RiskMonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/treasury/risk")
@CrossOrigin(origins = "*")
public class RiskMonitoringController {

    @Autowired
    private RiskMonitoringService riskMonitoringService;

    @PostMapping("/calculate-metrics")
    public ResponseEntity<?> calculateRiskMetrics(
            @RequestParam String currency,
            @RequestParam LocalDate calculationDate) {
        try {
            Map<String, Object> result = riskMonitoringService.calculateRiskMetrics(currency, calculationDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Risk metrics calculated successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/analysis")
    public ResponseEntity<?> performRiskAnalysis(@RequestBody RiskAnalysisRequest request) {
        try {
            Map<String, Object> analysis = riskMonitoringService.performRiskAnalysis(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "analysis", analysis
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getRiskDashboard(@RequestParam String currency) {
        try {
            Map<String, Object> dashboard = riskMonitoringService.getRiskDashboard(currency);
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

    @GetMapping("/alerts")
    public ResponseEntity<?> getRiskAlerts(@RequestParam String currency) {
        try {
            Map<String, Object> alerts = riskMonitoringService.getRiskAlerts(currency);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "alerts", alerts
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
        return ResponseEntity.ok(Map.of("status", "Risk Monitoring Service is healthy"));
    }
}
