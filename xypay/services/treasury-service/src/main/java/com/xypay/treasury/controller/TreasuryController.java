package com.xypay.treasury.controller;

import com.xypay.treasury.dto.LiquidityRequest;
import com.xypay.treasury.dto.TreasuryPositionRequest;
import com.xypay.treasury.service.TreasuryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury")
@CrossOrigin(origins = "*")
public class TreasuryController {

    @Autowired
    private TreasuryService treasuryService;

    @PostMapping("/liquidity/calculate")
    public ResponseEntity<?> calculateLiquidity(@RequestBody LiquidityRequest request) {
        try {
            var result = treasuryService.calculateLiquidity(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "liquidity", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/position/create")
    public ResponseEntity<?> createPosition(@RequestBody TreasuryPositionRequest request) {
        try {
            var result = treasuryService.createPosition(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "positionId", result.get("positionId"),
                "message", "Treasury position created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/positions")
    public ResponseEntity<?> getAllPositions() {
        try {
            var positions = treasuryService.getAllPositions();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "positions", positions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/positions/{positionId}")
    public ResponseEntity<?> getPosition(@PathVariable UUID positionId) {
        try {
            var position = treasuryService.getPosition(positionId);
            return ResponseEntity.ok(position);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/risk/calculate")
    public ResponseEntity<?> calculateRisk() {
        try {
            var riskMetrics = treasuryService.calculateRiskMetrics();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "riskMetrics", riskMetrics
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getTreasuryDashboard() {
        try {
            var dashboard = treasuryService.getTreasuryDashboard();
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

    @GetMapping("/comprehensive-overview")
    public ResponseEntity<?> getComprehensiveOverview(@RequestParam String currency) {
        try {
            var overview = treasuryService.getComprehensiveTreasuryOverview(currency);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "overview", overview
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/performance-metrics")
    public ResponseEntity<?> getPerformanceMetrics(
            @RequestParam String currency,
            @RequestParam String fromDate,
            @RequestParam String toDate) {
        try {
            var performance = treasuryService.getTreasuryPerformanceMetrics(
                currency, 
                java.time.LocalDate.parse(fromDate), 
                java.time.LocalDate.parse(toDate)
            );
            return ResponseEntity.ok(Map.of(
                "success", true,
                "performance", performance
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/alerts")
    public ResponseEntity<?> getTreasuryAlerts(@RequestParam String currency) {
        try {
            var alerts = treasuryService.getTreasuryAlerts(currency);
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

    @GetMapping("/regulatory-reporting")
    public ResponseEntity<?> getRegulatoryReporting(@RequestParam String currency) {
        try {
            var reporting = treasuryService.getRegulatoryReporting(currency);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "reporting", reporting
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
        return ResponseEntity.ok(Map.of("status", "Treasury Service is healthy"));
    }
}
