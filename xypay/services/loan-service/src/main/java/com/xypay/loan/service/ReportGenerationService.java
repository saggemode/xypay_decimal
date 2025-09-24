package com.xypay.loan.service;

import com.xypay.loan.domain.ComplianceReport;
import com.xypay.loan.dto.ComplianceReportRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReportGenerationService {

    @Autowired
    private ComplianceReportingService complianceReportingService;

    public String generateReportFile(ComplianceReport report, ComplianceReportRequest request) {
        try {
            String fileName = generateFileName(report);
            String filePath = createReportDirectory() + "/" + fileName;
            
            switch (report.getFileFormat().toUpperCase()) {
                case "PDF":
                    return generatePDFReport(report, filePath);
                case "EXCEL":
                    return generateExcelReport(report, filePath);
                case "CSV":
                    return generateCSVReport(report, filePath);
                case "XML":
                    return generateXMLReport(report, filePath);
                default:
                    return generateTextReport(report, filePath);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate report file: " + e.getMessage());
        }
    }

    private String generateFileName(ComplianceReport report) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("%s_%s_%s.%s", 
            report.getReportType().toLowerCase(),
            report.getRegulatoryAuthority(),
            timestamp,
            report.getFileFormat().toLowerCase());
    }

    private String createReportDirectory() throws IOException {
        String reportsDir = "reports/compliance";
        Path path = Paths.get(reportsDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        return reportsDir;
    }

    private String generatePDFReport(ComplianceReport report, String filePath) {
        // In a real implementation, use a PDF library like iText or Apache PDFBox
        // For now, generate a simple text file
        return generateTextReport(report, filePath.replace(".pdf", ".txt"));
    }

    private String generateExcelReport(ComplianceReport report, String filePath) {
        // In a real implementation, use Apache POI for Excel generation
        // For now, generate a CSV file
        return generateCSVReport(report, filePath.replace(".xlsx", ".csv"));
    }

    private String generateCSVReport(ComplianceReport report, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            // Write CSV header
            writer.append("Metric,Value\n");
            
            // Write basic metrics
            writer.append("Total Loans,").append(String.valueOf(report.getTotalLoans())).append("\n");
            writer.append("Total Exposure,").append(report.getTotalExposure().toString()).append("\n");
            writer.append("Performing Loans,").append(String.valueOf(report.getPerformingLoans())).append("\n");
            writer.append("Non-Performing Loans,").append(String.valueOf(report.getNonPerformingLoans())).append("\n");
            writer.append("Overdue Loans,").append(String.valueOf(report.getOverdueLoans())).append("\n");
            writer.append("Default Rate,").append(report.getDefaultRate().toString()).append("\n");
            writer.append("Provision for Losses,").append(report.getProvisionForLosses().toString()).append("\n");
            writer.append("Capital Adequacy Ratio,").append(report.getCapitalAdequacyRatio().toString()).append("\n");
            writer.append("Liquidity Ratio,").append(report.getLiquidityRatio().toString()).append("\n");
            writer.append("Concentration Risk,").append(report.getConcentrationRisk().toString()).append("\n");
            
            // Write reporting period
            writer.append("Reporting Period Start,").append(report.getReportingPeriodStart().toString()).append("\n");
            writer.append("Reporting Period End,").append(report.getReportingPeriodEnd().toString()).append("\n");
            writer.append("Generated At,").append(LocalDateTime.now().toString()).append("\n");
            
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate CSV report: " + e.getMessage());
        }
    }

    private String generateXMLReport(ComplianceReport report, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.append("<ComplianceReport>\n");
            writer.append("  <ReportInfo>\n");
            writer.append("    <ReportType>").append(report.getReportType()).append("</ReportType>\n");
            writer.append("    <ReportName>").append(report.getReportName()).append("</ReportName>\n");
            writer.append("    <RegulatoryAuthority>").append(report.getRegulatoryAuthority()).append("</RegulatoryAuthority>\n");
            writer.append("    <ReportingPeriod>\n");
            writer.append("      <Start>").append(report.getReportingPeriodStart().toString()).append("</Start>\n");
            writer.append("      <End>").append(report.getReportingPeriodEnd().toString()).append("</End>\n");
            writer.append("    </ReportingPeriod>\n");
            writer.append("  </ReportInfo>\n");
            
            writer.append("  <PortfolioMetrics>\n");
            writer.append("    <TotalLoans>").append(String.valueOf(report.getTotalLoans())).append("</TotalLoans>\n");
            writer.append("    <TotalExposure>").append(report.getTotalExposure().toString()).append("</TotalExposure>\n");
            writer.append("    <PerformingLoans>").append(String.valueOf(report.getPerformingLoans())).append("</PerformingLoans>\n");
            writer.append("    <NonPerformingLoans>").append(String.valueOf(report.getNonPerformingLoans())).append("</NonPerformingLoans>\n");
            writer.append("    <OverdueLoans>").append(String.valueOf(report.getOverdueLoans())).append("</OverdueLoans>\n");
            writer.append("    <DefaultRate>").append(report.getDefaultRate().toString()).append("</DefaultRate>\n");
            writer.append("    <ProvisionForLosses>").append(report.getProvisionForLosses().toString()).append("</ProvisionForLosses>\n");
            writer.append("    <CapitalAdequacyRatio>").append(report.getCapitalAdequacyRatio().toString()).append("</CapitalAdequacyRatio>\n");
            writer.append("    <LiquidityRatio>").append(report.getLiquidityRatio().toString()).append("</LiquidityRatio>\n");
            writer.append("    <ConcentrationRisk>").append(report.getConcentrationRisk().toString()).append("</ConcentrationRisk>\n");
            writer.append("  </PortfolioMetrics>\n");
            
            writer.append("  <Distributions>\n");
            writer.append("    <SectorDistribution>").append(report.getSectorDistribution()).append("</SectorDistribution>\n");
            writer.append("    <GeographicDistribution>").append(report.getGeographicDistribution()).append("</GeographicDistribution>\n");
            writer.append("    <RiskDistribution>").append(report.getRiskDistribution()).append("</RiskDistribution>\n");
            writer.append("  </Distributions>\n");
            
            writer.append("  <ComplianceMetrics>").append(report.getComplianceMetrics()).append("</ComplianceMetrics>\n");
            writer.append("  <RegulatoryRatios>").append(report.getRegulatoryRatios()).append("</RegulatoryRatios>\n");
            writer.append("  <AuditTrail>").append(report.getAuditTrail()).append("</AuditTrail>\n");
            
            writer.append("</ComplianceReport>\n");
            
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate XML report: " + e.getMessage());
        }
    }

    private String generateTextReport(ComplianceReport report, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("COMPLIANCE REPORT\n");
            writer.append("================\n\n");
            
            writer.append("Report Information:\n");
            writer.append("  Report Type: ").append(report.getReportType()).append("\n");
            writer.append("  Report Name: ").append(report.getReportName()).append("\n");
            writer.append("  Regulatory Authority: ").append(report.getRegulatoryAuthority()).append("\n");
            writer.append("  Reporting Period: ").append(report.getReportingPeriodStart().toString())
                  .append(" to ").append(report.getReportingPeriodEnd().toString()).append("\n");
            writer.append("  Generated At: ").append(LocalDateTime.now().toString()).append("\n\n");
            
            writer.append("Portfolio Metrics:\n");
            writer.append("  Total Loans: ").append(String.valueOf(report.getTotalLoans())).append("\n");
            writer.append("  Total Exposure: ").append(report.getTotalExposure().toString()).append("\n");
            writer.append("  Performing Loans: ").append(String.valueOf(report.getPerformingLoans())).append("\n");
            writer.append("  Non-Performing Loans: ").append(String.valueOf(report.getNonPerformingLoans())).append("\n");
            writer.append("  Overdue Loans: ").append(String.valueOf(report.getOverdueLoans())).append("\n");
            writer.append("  Default Rate: ").append(report.getDefaultRate().toString()).append("\n");
            writer.append("  Provision for Losses: ").append(report.getProvisionForLosses().toString()).append("\n\n");
            
            writer.append("Regulatory Ratios:\n");
            writer.append("  Capital Adequacy Ratio: ").append(report.getCapitalAdequacyRatio().toString()).append("\n");
            writer.append("  Liquidity Ratio: ").append(report.getLiquidityRatio().toString()).append("\n");
            writer.append("  Concentration Risk: ").append(report.getConcentrationRisk().toString()).append("\n\n");
            
            writer.append("Distributions:\n");
            writer.append("  Sector Distribution: ").append(report.getSectorDistribution()).append("\n");
            writer.append("  Geographic Distribution: ").append(report.getGeographicDistribution()).append("\n");
            writer.append("  Risk Distribution: ").append(report.getRiskDistribution()).append("\n\n");
            
            writer.append("Compliance Metrics: ").append(report.getComplianceMetrics()).append("\n");
            writer.append("Regulatory Ratios: ").append(report.getRegulatoryRatios()).append("\n");
            writer.append("Audit Trail: ").append(report.getAuditTrail()).append("\n");
            
            return filePath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate text report: " + e.getMessage());
        }
    }

    public Map<String, Object> generateDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Get latest portfolio metrics
        PortfolioMetrics latestMetrics = complianceReportingService.calculatePortfolioMetrics(
            LocalDateTime.now().minusMonths(1).toLocalDate(),
            LocalDateTime.now().toLocalDate()
        );
        
        dashboard.put("totalLoans", latestMetrics.getTotalLoans());
        dashboard.put("totalExposure", latestMetrics.getTotalExposure());
        dashboard.put("performingLoans", latestMetrics.getPerformingLoans());
        dashboard.put("nonPerformingLoans", latestMetrics.getNonPerformingLoans());
        dashboard.put("defaultRate", latestMetrics.getDefaultRate());
        dashboard.put("capitalAdequacyRatio", latestMetrics.getCapitalAdequacyRatio());
        dashboard.put("liquidityRatio", latestMetrics.getLiquidityRatio());
        dashboard.put("concentrationRisk", latestMetrics.getConcentrationRisk());
        
        // Add trend data (simplified)
        Map<String, Object> trends = new HashMap<>();
        trends.put("loanGrowth", calculateLoanGrowth());
        trends.put("exposureGrowth", calculateExposureGrowth());
        trends.put("defaultRateTrend", calculateDefaultRateTrend());
        dashboard.put("trends", trends);
        
        return dashboard;
    }

    private Double calculateLoanGrowth() {
        // Simplified calculation - in production, get historical data
        return 5.2; // 5.2% growth
    }

    private Double calculateExposureGrowth() {
        // Simplified calculation - in production, get historical data
        return 8.7; // 8.7% growth
    }

    private Double calculateDefaultRateTrend() {
        // Simplified calculation - in production, get historical data
        return -0.3; // -0.3% improvement
    }
}
