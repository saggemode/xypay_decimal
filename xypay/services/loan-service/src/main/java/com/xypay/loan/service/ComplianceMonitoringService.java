package com.xypay.loan.service;

import com.xypay.loan.config.ComplianceConfiguration;
import com.xypay.loan.domain.PortfolioMetrics;
import com.xypay.loan.repository.PortfolioMetricsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComplianceMonitoringService {

    @Autowired
    private ComplianceConfiguration complianceConfig;

    @Autowired
    private PortfolioMetricsRepository portfolioMetricsRepository;

    @Autowired
    private ComplianceReportingService complianceReportingService;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 9 * * ?") // Run daily at 9 AM
    public void performDailyComplianceCheck() {
        try {
            Map<String, Object> complianceStatus = checkComplianceStatus();
            
            // Check for violations
            if (hasComplianceViolations(complianceStatus)) {
                handleComplianceViolations(complianceStatus);
            }
            
            // Generate alerts if needed
            generateComplianceAlerts(complianceStatus);
            
        } catch (Exception e) {
            System.err.println("Error in daily compliance check: " + e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 0 1 * ?") // Run monthly on the 1st
    public void performMonthlyComplianceReport() {
        try {
            LocalDate endDate = LocalDate.now().minusDays(1);
            LocalDate startDate = endDate.minusMonths(1);
            
            // Generate monthly compliance report
            generateMonthlyComplianceReport(startDate, endDate);
            
        } catch (Exception e) {
            System.err.println("Error in monthly compliance report: " + e.getMessage());
        }
    }

    public Map<String, Object> checkComplianceStatus() {
        Map<String, Object> status = new HashMap<>();
        
        // Get latest portfolio metrics
        PortfolioMetrics latestMetrics = getLatestPortfolioMetrics();
        
        if (latestMetrics != null) {
            // Check capital adequacy ratio
            BigDecimal capitalRatio = latestMetrics.getCapitalAdequacyRatio();
            BigDecimal minCapitalRatio = complianceConfig.getRisk().getMinCapitalAdequacyRatio();
            status.put("capitalAdequacyRatio", Map.of(
                "current", capitalRatio,
                "required", minCapitalRatio,
                "compliant", capitalRatio.compareTo(minCapitalRatio) >= 0
            ));
            
            // Check liquidity ratio
            BigDecimal liquidityRatio = latestMetrics.getLiquidityRatio();
            BigDecimal minLiquidityRatio = complianceConfig.getRisk().getMinLiquidityRatio();
            status.put("liquidityRatio", Map.of(
                "current", liquidityRatio,
                "required", minLiquidityRatio,
                "compliant", liquidityRatio.compareTo(minLiquidityRatio) >= 0
            ));
            
            // Check default rate
            BigDecimal defaultRate = latestMetrics.getDefaultRate();
            BigDecimal maxDefaultRate = complianceConfig.getRisk().getMaxDefaultRate();
            status.put("defaultRate", Map.of(
                "current", defaultRate,
                "maximum", maxDefaultRate,
                "compliant", defaultRate.compareTo(maxDefaultRate) <= 0
            ));
            
            // Check concentration risk
            BigDecimal concentrationRisk = latestMetrics.getConcentrationRisk();
            BigDecimal maxConcentrationRisk = complianceConfig.getRisk().getMaxConcentrationRisk();
            status.put("concentrationRisk", Map.of(
                "current", concentrationRisk,
                "maximum", maxConcentrationRisk,
                "compliant", concentrationRisk.compareTo(maxConcentrationRisk) <= 0
            ));
            
            // Overall compliance status
            boolean overallCompliant = (Boolean) status.get("capitalAdequacyRatio") + 
                                     (Boolean) status.get("liquidityRatio") + 
                                     (Boolean) status.get("defaultRate") + 
                                     (Boolean) status.get("concentrationRisk") == 4;
            status.put("overallCompliant", overallCompliant);
        }
        
        return status;
    }

    private PortfolioMetrics getLatestPortfolioMetrics() {
        List<PortfolioMetrics> latestMetrics = portfolioMetricsRepository.findLatestMetrics(1);
        return latestMetrics.isEmpty() ? null : latestMetrics.get(0);
    }

    private boolean hasComplianceViolations(Map<String, Object> complianceStatus) {
        return !(Boolean) complianceStatus.get("overallCompliant");
    }

    private void handleComplianceViolations(Map<String, Object> complianceStatus) {
        // Log violations
        System.err.println("Compliance violations detected: " + complianceStatus);
        
        // Send notifications
        notificationService.sendComplianceViolationAlert(complianceStatus);
        
        // Create audit trail
        complianceReportingService.createAuditTrail(
            "COMPLIANCE", 
            java.util.UUID.randomUUID(), 
            "COMPLIANCE_VIOLATION", 
            "SYSTEM", 
            "COMPLIANCE_MONITOR"
        );
    }

    private void generateComplianceAlerts(Map<String, Object> complianceStatus) {
        // Check for warning thresholds (80% of limits)
        Map<String, Object> alerts = new HashMap<>();
        
        Map<String, Object> capitalRatio = (Map<String, Object>) complianceStatus.get("capitalAdequacyRatio");
        BigDecimal currentCapital = (BigDecimal) capitalRatio.get("current");
        BigDecimal requiredCapital = (BigDecimal) capitalRatio.get("required");
        BigDecimal warningThreshold = requiredCapital.multiply(new BigDecimal("1.2")); // 120% of required
        
        if (currentCapital.compareTo(warningThreshold) < 0) {
            alerts.put("capitalAdequacyWarning", "Capital adequacy ratio approaching minimum threshold");
        }
        
        Map<String, Object> liquidityRatio = (Map<String, Object>) complianceStatus.get("liquidityRatio");
        BigDecimal currentLiquidity = (BigDecimal) liquidityRatio.get("current");
        BigDecimal requiredLiquidity = (BigDecimal) liquidityRatio.get("required");
        BigDecimal warningThresholdLiquidity = requiredLiquidity.multiply(new BigDecimal("1.2")); // 120% of required
        
        if (currentLiquidity.compareTo(warningThresholdLiquidity) < 0) {
            alerts.put("liquidityWarning", "Liquidity ratio approaching minimum threshold");
        }
        
        if (!alerts.isEmpty()) {
            notificationService.sendComplianceWarningAlert(alerts);
        }
    }

    private void generateMonthlyComplianceReport(LocalDate startDate, LocalDate endDate) {
        try {
            // Calculate portfolio metrics for the month
            PortfolioMetrics metrics = complianceReportingService.calculatePortfolioMetrics(startDate, endDate);
            
            // Create compliance report request
            ComplianceReportRequest request = new ComplianceReportRequest();
            request.setReportType("REGULATORY");
            request.setReportName("Monthly Compliance Report - " + startDate.getMonth() + " " + startDate.getYear());
            request.setReportDescription("Monthly regulatory compliance report");
            request.setReportingPeriodStart(startDate);
            request.setReportingPeriodEnd(endDate);
            request.setRegulatoryAuthority("CBN");
            request.setReportingFrequency("MONTHLY");
            request.setFileFormat("PDF");
            request.setIsAutomated(true);
            request.setGeneratedBy("SYSTEM");
            
            // Generate the report
            complianceReportingService.generateComplianceReport(request);
            
        } catch (Exception e) {
            System.err.println("Error generating monthly compliance report: " + e.getMessage());
        }
    }

    public Map<String, Object> getComplianceDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get current compliance status
        Map<String, Object> complianceStatus = checkComplianceStatus();
        dashboard.put("complianceStatus", complianceStatus);
        
        // Get latest metrics
        PortfolioMetrics latestMetrics = getLatestPortfolioMetrics();
        if (latestMetrics != null) {
            dashboard.put("latestMetrics", Map.of(
                "totalLoans", latestMetrics.getTotalLoans(),
                "totalExposure", latestMetrics.getTotalExposure(),
                "defaultRate", latestMetrics.getDefaultRate(),
                "capitalAdequacyRatio", latestMetrics.getCapitalAdequacyRatio(),
                "liquidityRatio", latestMetrics.getLiquidityRatio(),
                "concentrationRisk", latestMetrics.getConcentrationRisk()
            ));
        }
        
        // Get trend data
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(6);
        List<Object[]> trendData = portfolioMetricsRepository.getMetricsTrend(startDate, endDate);
        dashboard.put("trendData", trendData);
        
        // Get compliance alerts
        Map<String, Object> alerts = getComplianceAlerts();
        dashboard.put("alerts", alerts);
        
        return dashboard;
    }

    private Map<String, Object> getComplianceAlerts() {
        Map<String, Object> alerts = new HashMap<>();
        
        // Check for overdue reports
        // This would typically query the compliance report repository
        alerts.put("overdueReports", 0);
        
        // Check for upcoming deadlines
        alerts.put("upcomingDeadlines", 0);
        
        // Check for violations
        Map<String, Object> complianceStatus = checkComplianceStatus();
        alerts.put("violations", hasComplianceViolations(complianceStatus) ? 1 : 0);
        
        return alerts;
    }

    public Map<String, Object> getRegulatoryRequirementsStatus() {
        Map<String, Object> status = new HashMap<>();
        
        // Get active regulatory requirements
        List<com.xypay.loan.domain.RegulatoryRequirement> requirements = 
            complianceReportingService.getRegulatoryRequirements(null, true);
        
        status.put("totalRequirements", requirements.size());
        status.put("mandatoryRequirements", requirements.stream()
            .filter(req -> req.getIsMandatory())
            .count());
        
        // Check compliance with each requirement
        Map<String, Object> complianceMap = new HashMap<>();
        for (com.xypay.loan.domain.RegulatoryRequirement requirement : requirements) {
            complianceMap.put(requirement.getRequirementCode(), Map.of(
                "name", requirement.getRequirementName(),
                "frequency", requirement.getReportingFrequency(),
                "deadline", requirement.getReportingDeadlineDays(),
                "compliant", true // This would be calculated based on actual compliance
            ));
        }
        
        status.put("requirements", complianceMap);
        
        return status;
    }
}
