package com.xypay.loan.controller;

import com.xypay.loan.dto.RiskAssessmentRequest;
import com.xypay.loan.dto.RiskAssessmentResponse;
import com.xypay.loan.service.RiskAssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/risk-assessment")
@CrossOrigin(origins = "*")
public class RiskAssessmentController {

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    @PostMapping("/assess")
    public ResponseEntity<?> assessRisk(@Valid @RequestBody RiskAssessmentRequest request) {
        try {
            Map<String, Object> result = riskAssessmentService.assessRisk(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "riskAssessment", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/customer/{customerId}/risk-profile")
    public ResponseEntity<?> getCustomerRiskProfile(@PathVariable UUID customerId) {
        try {
            Map<String, Object> riskProfile = riskAssessmentService.getCustomerRiskProfile(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "riskProfile", riskProfile
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/customer/{customerId}/update-risk-factors")
    public ResponseEntity<?> updateRiskFactors(@PathVariable UUID customerId,
                                             @RequestBody Map<String, Object> riskFactors) {
        try {
            Map<String, Object> result = riskAssessmentService.updateRiskFactors(customerId, riskFactors);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "result", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/portfolio/risk-summary")
    public ResponseEntity<?> getPortfolioRiskSummary() {
        try {
            Map<String, Object> riskSummary = riskAssessmentService.getPortfolioRiskSummary();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "riskSummary", riskSummary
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
            "service", "risk-assessment-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
