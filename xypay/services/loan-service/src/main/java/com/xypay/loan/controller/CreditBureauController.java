package com.xypay.loan.controller;

import com.xypay.loan.service.CreditBureauService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/credit-bureau")
@CrossOrigin(origins = "*")
public class CreditBureauController {

    @Autowired
    private CreditBureauService creditBureauService;

    @GetMapping("/customer/{customerId}/report")
    public ResponseEntity<?> getCreditReport(@PathVariable UUID customerId) {
        try {
            Map<String, Object> report = creditBureauService.getCreditReport(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "creditReport", report
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/customer/{customerId}/score")
    public ResponseEntity<?> getCreditScore(@PathVariable UUID customerId) {
        try {
            Map<String, Object> score = creditBureauService.getCreditScore(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "creditScore", score
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/customer/{customerId}/history")
    public ResponseEntity<?> getCreditHistory(@PathVariable UUID customerId) {
        try {
            Map<String, Object> history = creditBureauService.getCreditHistory(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "creditHistory", history
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/customer/{customerId}/verify-identity")
    public ResponseEntity<?> verifyIdentity(@PathVariable UUID customerId,
                                          @RequestBody Map<String, String> identityData) {
        try {
            boolean verified = creditBureauService.verifyIdentity(customerId, identityData);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "verified", verified
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/customer/{customerId}/fraud-alerts")
    public ResponseEntity<?> getFraudAlerts(@PathVariable UUID customerId) {
        try {
            Map<String, Object> alerts = creditBureauService.getFraudAlerts(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "fraudAlerts", alerts
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "service", "credit-bureau-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
