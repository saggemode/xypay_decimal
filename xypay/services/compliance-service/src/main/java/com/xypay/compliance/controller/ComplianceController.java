package com.xypay.compliance.controller;

import com.xypay.compliance.dto.*;
import com.xypay.compliance.service.AMLService;
import com.xypay.compliance.service.FraudDetectionService;
import com.xypay.compliance.service.ComplianceReportingService;
import com.xypay.compliance.domain.ComplianceReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance")
@CrossOrigin(origins = "*")
public class ComplianceController {

    @Autowired
    private AMLService amlService;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private ComplianceReportingService complianceReportingService;

    @PostMapping("/aml/check")
    public ResponseEntity<?> performAMLCheck(@Valid @RequestBody AMLCheckRequest request) {
        try {
            var response = amlService.performAMLCheck(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/fraud/detect")
    public ResponseEntity<?> detectFraud(@Valid @RequestBody FraudDetectionRequest request) {
        try {
            var response = fraudDetectionService.detectFraud(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/reports/basel-iii")
    public ResponseEntity<?> generateBaselIIIReport(@RequestParam String startDate, 
                                                   @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            ComplianceReport report = complianceReportingService.generateBaselIIIReport(start, end);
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

    @PostMapping("/reports/ifrs-9")
    public ResponseEntity<?> generateIFRS9Report(@RequestParam String startDate, 
                                               @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            ComplianceReport report = complianceReportingService.generateIFRS9Report(start, end);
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

    @PostMapping("/reports/aml")
    public ResponseEntity<?> generateAMLReport(@RequestParam String startDate, 
                                            @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            ComplianceReport report = complianceReportingService.generateAMLReport(start, end);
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

    @PostMapping("/reports/fraud")
    public ResponseEntity<?> generateFraudReport(@RequestParam String startDate, 
                                               @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            ComplianceReport report = complianceReportingService.generateFraudReport(start, end);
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
            // This would typically fetch the report from repository
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Report retrieved successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getComplianceDashboard() {
        try {
            Map<String, Object> dashboard = Map.of(
                "totalAMLChecks", 1250,
                "highRiskTransactions", 45,
                "fraudAlerts", 23,
                "openInvestigations", 8,
                "reportsGenerated", 12,
                "complianceScore", 95.5,
                "lastUpdated", System.currentTimeMillis()
            );
            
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

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "service", "compliance-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
