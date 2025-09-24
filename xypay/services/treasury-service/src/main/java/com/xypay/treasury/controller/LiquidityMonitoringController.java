package com.xypay.treasury.controller;

import com.xypay.treasury.dto.LiquidityAnalysisRequest;
import com.xypay.treasury.service.LiquidityMonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/treasury/liquidity")
@CrossOrigin(origins = "*")
public class LiquidityMonitoringController {

    @Autowired
    private LiquidityMonitoringService liquidityMonitoringService;

    @PostMapping("/calculate-position")
    public ResponseEntity<?> calculateLiquidityPosition(
            @RequestParam String currency,
            @RequestParam LocalDate positionDate) {
        try {
            Map<String, Object> result = liquidityMonitoringService.calculateLiquidityPosition(currency, positionDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Liquidity position calculated successfully",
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
    public ResponseEntity<?> performLiquidityAnalysis(@RequestBody LiquidityAnalysisRequest request) {
        try {
            Map<String, Object> analysis = liquidityMonitoringService.performLiquidityAnalysis(request);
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
    public ResponseEntity<?> getLiquidityDashboard(@RequestParam String currency) {
        try {
            Map<String, Object> dashboard = liquidityMonitoringService.getLiquidityDashboard(currency);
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
    public ResponseEntity<?> getLiquidityAlerts(@RequestParam String currency) {
        try {
            Map<String, Object> alerts = liquidityMonitoringService.getLiquidityAlerts(currency);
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
        return ResponseEntity.ok(Map.of("status", "Liquidity Monitoring Service is healthy"));
    }
}
