package com.xypay.loan.controller;

import com.xypay.loan.domain.ComplianceReport;
import com.xypay.loan.domain.PortfolioMetrics;
import com.xypay.loan.domain.RegulatoryRequirement;
import com.xypay.loan.domain.AuditTrail;
import com.xypay.loan.dto.*;
import com.xypay.loan.service.ComplianceReportingService;
import com.xypay.loan.service.ReportGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance")
@CrossOrigin(origins = "*")
public class ComplianceReportingController {

    @Autowired
    private ComplianceReportingService complianceReportingService;

    @Autowired
    private ReportGenerationService reportGenerationService;

    // Compliance Report Management
    @PostMapping("/reports/generate")
    public ResponseEntity<?> generateComplianceReport(@Valid @RequestBody ComplianceReportRequest request) {
        try {
            ComplianceReport report = complianceReportingService.generateComplianceReport(request);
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

    @GetMapping("/reports")
    public ResponseEntity<?> getComplianceReports(@RequestParam(required = false) String reportType,
                                                @RequestParam(required = false) String status) {
        try {
            List<ComplianceReport> reports = complianceReportingService.getComplianceReports(reportType, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "reports", reports
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<?> getComplianceReport(@PathVariable UUID reportId) {
        try {
            ComplianceReport report = complianceReportingService.getComplianceReport(reportId);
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

    @PostMapping("/reports/{reportId}/approve")
    public ResponseEntity<?> approveComplianceReport(@PathVariable UUID reportId,
                                                   @RequestParam String approvedBy) {
        try {
            ComplianceReport report = complianceReportingService.approveComplianceReport(reportId, approvedBy);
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

    @PostMapping("/reports/{reportId}/submit")
    public ResponseEntity<?> submitComplianceReport(@PathVariable UUID reportId,
                                                  @RequestParam String submittedBy) {
        try {
            ComplianceReport report = complianceReportingService.submitComplianceReport(reportId, submittedBy);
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

    // Portfolio Metrics
    @PostMapping("/metrics/calculate")
    public ResponseEntity<?> calculatePortfolioMetrics(@RequestParam String startDate,
                                                     @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(start, end);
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

    @GetMapping("/metrics/latest")
    public ResponseEntity<?> getLatestPortfolioMetrics() {
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusMonths(1);
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(startDate, endDate);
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

    @GetMapping("/metrics/trend")
    public ResponseEntity<?> getPortfolioMetricsTrend(@RequestParam String startDate,
                                                    @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            // This would typically call a service method to get trend data
            return ResponseEntity.ok(Map.of(
                "success", true,
                "trend", "Trend data would be calculated here"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Regulatory Requirements
    @PostMapping("/requirements")
    public ResponseEntity<?> createRegulatoryRequirement(@Valid @RequestBody RegulatoryRequirementRequest request) {
        try {
            RegulatoryRequirement requirement = complianceReportingService.createRegulatoryRequirement(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "requirement", requirement
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/requirements")
    public ResponseEntity<?> getRegulatoryRequirements(@RequestParam(required = false) String authority,
                                                     @RequestParam(required = false) Boolean isActive) {
        try {
            List<RegulatoryRequirement> requirements = complianceReportingService.getRegulatoryRequirements(authority, isActive);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "requirements", requirements
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/requirements/active")
    public ResponseEntity<?> getActiveRegulatoryRequirements() {
        try {
            List<RegulatoryRequirement> requirements = complianceReportingService.getRegulatoryRequirements(null, true);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "requirements", requirements
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/requirements/due-soon")
    public ResponseEntity<?> getRequirementsDueSoon(@RequestParam(defaultValue = "7") Integer days) {
        try {
            // This would typically call a service method to get requirements due soon
            return ResponseEntity.ok(Map.of(
                "success", true,
                "requirements", "Requirements due soon would be calculated here"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Audit Trail
    @GetMapping("/audit-trail")
    public ResponseEntity<?> getAuditTrail(@RequestParam(required = false) String entityType,
                                         @RequestParam(required = false) UUID entityId) {
        try {
            List<AuditTrail> auditTrail = complianceReportingService.getAuditTrail(entityType, entityId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "auditTrail", auditTrail
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/audit-trail/compliance")
    public ResponseEntity<?> getComplianceAuditTrail(@RequestParam String startDate,
                                                   @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            // This would typically call a service method to get compliance audit trail
            return ResponseEntity.ok(Map.of(
                "success", true,
                "auditTrail", "Compliance audit trail would be calculated here"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/audit-trail/create")
    public ResponseEntity<?> createAuditTrail(@RequestParam String entityType,
                                            @RequestParam UUID entityId,
                                            @RequestParam String action,
                                            @RequestParam String userId,
                                            @RequestParam String userRole) {
        try {
            complianceReportingService.createAuditTrail(entityType, entityId, action, userId, userRole);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Audit trail created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Dashboard and Analytics
    @GetMapping("/dashboard")
    public ResponseEntity<?> getComplianceDashboard() {
        try {
            Map<String, Object> dashboard = reportGenerationService.generateDashboardData();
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

    @GetMapping("/analytics/portfolio-summary")
    public ResponseEntity<?> getPortfolioSummary() {
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusMonths(1);
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "summary", Map.of(
                    "totalLoans", metrics.getTotalLoans(),
                    "totalExposure", metrics.getTotalExposure(),
                    "defaultRate", metrics.getDefaultRate(),
                    "capitalAdequacyRatio", metrics.getCapitalAdequacyRatio(),
                    "liquidityRatio", metrics.getLiquidityRatio()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/analytics/risk-distribution")
    public ResponseEntity<?> getRiskDistribution() {
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusMonths(1);
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "riskDistribution", metrics.getRiskDistribution()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/analytics/sector-distribution")
    public ResponseEntity<?> getSectorDistribution() {
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusMonths(1);
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "sectorDistribution", metrics.getSectorConcentration()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Report Generation
    @PostMapping("/reports/generate-file")
    public ResponseEntity<?> generateReportFile(@RequestParam UUID reportId,
                                             @RequestParam String fileFormat) {
        try {
            ComplianceReport report = complianceReportingService.getComplianceReport(reportId);
            ComplianceReportRequest request = new ComplianceReportRequest();
            request.setFileFormat(fileFormat);
            String filePath = reportGenerationService.generateReportFile(report, request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "filePath", filePath
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/reports/{reportId}/download")
    public ResponseEntity<?> downloadReport(@PathVariable UUID reportId) {
        try {
            ComplianceReport report = complianceReportingService.getComplianceReport(reportId);
            if (report.getFilePath() == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Report file not generated"
                ));
            }
            return ResponseEntity.ok(Map.of(
                "success", true,
                "filePath", report.getFilePath(),
                "fileName", report.getFilePath().substring(report.getFilePath().lastIndexOf("/") + 1)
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
            "service", "compliance-reporting-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
