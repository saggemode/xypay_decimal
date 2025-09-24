package com.xypay.analytics.controller;

import com.xypay.analytics.dto.ReportRequest;
import com.xypay.analytics.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        try {
            var dashboard = analyticsService.getDashboard();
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

    @PostMapping("/reports/generate")
    public ResponseEntity<?> generateReport(@RequestBody ReportRequest request) {
        try {
            var report = analyticsService.generateReport(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "report", report
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<?> getReport(@PathVariable UUID reportId) {
        try {
            var report = analyticsService.getReport(reportId);
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/metrics/transactions")
    public ResponseEntity<?> getTransactionMetrics() {
        try {
            var metrics = analyticsService.getTransactionMetrics();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "metrics", metrics
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/metrics/customers")
    public ResponseEntity<?> getCustomerMetrics() {
        try {
            var metrics = analyticsService.getCustomerMetrics();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "metrics", metrics
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/metrics/accounts")
    public ResponseEntity<?> getAccountMetrics() {
        try {
            var metrics = analyticsService.getAccountMetrics();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "metrics", metrics
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/trends/transactions")
    public ResponseEntity<?> getTransactionTrends(@RequestParam String period) {
        try {
            var trends = analyticsService.getTransactionTrends(period);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "trends", trends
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
        return ResponseEntity.ok(Map.of("status", "Analytics Service is healthy"));
    }
}
