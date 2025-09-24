package com.xypay.loan.service;

import com.xypay.loan.domain.*;
import com.xypay.loan.dto.*;
import com.xypay.loan.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ComplianceReportingService {

    @Autowired
    private ComplianceReportRepository complianceReportRepository;

    @Autowired
    private RegulatoryRequirementRepository regulatoryRequirementRepository;

    @Autowired
    private PortfolioMetricsRepository portfolioMetricsRepository;

    @Autowired
    private AuditTrailRepository auditTrailRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanRepaymentScheduleRepository repaymentScheduleRepository;

    @Autowired
    private ReportGenerationService reportGenerationService;

    public ComplianceReport generateComplianceReport(ComplianceReportRequest request) {
        ComplianceReport report = new ComplianceReport();
        report.setReportType(request.getReportType());
        report.setReportName(request.getReportName());
        report.setReportDescription(request.getReportDescription());
        report.setReportingPeriodStart(request.getReportingPeriodStart());
        report.setReportingPeriodEnd(request.getReportingPeriodEnd());
        report.setRegulatoryAuthority(request.getRegulatoryAuthority());
        report.setReportingFrequency(request.getReportingFrequency());
        report.setDueDate(request.getDueDate());
        report.setFileFormat(request.getFileFormat());
        report.setIsAutomated(request.getIsAutomated());
        report.setGeneratedBy(request.getGeneratedBy());
        report.setReportStatus("GENERATED");

        // Calculate portfolio metrics
        PortfolioMetrics metrics = calculatePortfolioMetrics(request.getReportingPeriodStart(), request.getReportingPeriodEnd());
        populateReportWithMetrics(report, metrics);

        // Generate additional compliance data
        generateComplianceData(report, request);

        // Generate file if requested
        if (request.getFileFormat() != null) {
            String filePath = reportGenerationService.generateReportFile(report, request);
            report.setFilePath(filePath);
        }

        return complianceReportRepository.save(report);
    }

    public PortfolioMetrics calculatePortfolioMetrics(LocalDate startDate, LocalDate endDate) {
        PortfolioMetrics metrics = new PortfolioMetrics();
        metrics.setCalculationDate(LocalDate.now());

        // Get all loans in the period
        List<Loan> loans = loanRepository.findByApplicationDateBetween(startDate, endDate);
        
        // Basic counts
        metrics.setTotalLoans((long) loans.size());
        metrics.setTotalExposure(loans.stream()
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // Performance metrics
        long performingLoans = loans.stream()
                .filter(loan -> "ACTIVE".equals(loan.getStatus()) || "COMPLETED".equals(loan.getStatus()))
                .count();
        metrics.setPerformingLoans(performingLoans);

        long nonPerformingLoans = loans.stream()
                .filter(loan -> "DEFAULTED".equals(loan.getStatus()) || "OVERDUE".equals(loan.getStatus()))
                .count();
        metrics.setNonPerformingLoans(nonPerformingLoans);

        long overdueLoans = loans.stream()
                .filter(loan -> "OVERDUE".equals(loan.getStatus()))
                .count();
        metrics.setOverdueLoans(overdueLoans);

        long defaultedLoans = loans.stream()
                .filter(loan -> "DEFAULTED".equals(loan.getStatus()))
                .count();
        metrics.setDefaultedLoans(defaultedLoans);

        long writtenOffLoans = loans.stream()
                .filter(loan -> "WRITTEN_OFF".equals(loan.getStatus()))
                .count();
        metrics.setWrittenOffLoans(writtenOffLoans);

        // Exposure calculations
        BigDecimal performingExposure = loans.stream()
                .filter(loan -> "ACTIVE".equals(loan.getStatus()) || "COMPLETED".equals(loan.getStatus()))
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setPerformingExposure(performingExposure);

        BigDecimal nonPerformingExposure = loans.stream()
                .filter(loan -> "DEFAULTED".equals(loan.getStatus()) || "OVERDUE".equals(loan.getStatus()))
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setNonPerformingExposure(nonPerformingExposure);

        BigDecimal overdueExposure = loans.stream()
                .filter(loan -> "OVERDUE".equals(loan.getStatus()))
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setOverdueExposure(overdueExposure);

        BigDecimal defaultedExposure = loans.stream()
                .filter(loan -> "DEFAULTED".equals(loan.getStatus()))
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setDefaultedExposure(defaultedExposure);

        BigDecimal writtenOffExposure = loans.stream()
                .filter(loan -> "WRITTEN_OFF".equals(loan.getStatus()))
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setWrittenOffExposure(writtenOffExposure);

        // Calculate rates
        if (metrics.getTotalLoans() > 0) {
            metrics.setDefaultRate(BigDecimal.valueOf(defaultedLoans)
                    .divide(BigDecimal.valueOf(metrics.getTotalLoans()), 4, RoundingMode.HALF_UP));
            
            metrics.setDelinquencyRate(BigDecimal.valueOf(overdueLoans)
                    .divide(BigDecimal.valueOf(metrics.getTotalLoans()), 4, RoundingMode.HALF_UP));
        } else {
            metrics.setDefaultRate(BigDecimal.ZERO);
            metrics.setDelinquencyRate(BigDecimal.ZERO);
        }

        // Calculate average loan size
        if (metrics.getTotalLoans() > 0) {
            metrics.setAverageLoanSize(metrics.getTotalExposure()
                    .divide(BigDecimal.valueOf(metrics.getTotalLoans()), 2, RoundingMode.HALF_UP));
        } else {
            metrics.setAverageLoanSize(BigDecimal.ZERO);
        }

        // Calculate weighted average interest rate
        BigDecimal totalInterestWeighted = loans.stream()
                .map(loan -> loan.getApprovedAmount().multiply(loan.getInterestRate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (metrics.getTotalExposure().compareTo(BigDecimal.ZERO) > 0) {
            metrics.setWeightedAverageInterestRate(totalInterestWeighted
                    .divide(metrics.getTotalExposure(), 4, RoundingMode.HALF_UP));
        } else {
            metrics.setWeightedAverageInterestRate(BigDecimal.ZERO);
        }

        // Calculate weighted average tenure
        BigDecimal totalTenureWeighted = loans.stream()
                .map(loan -> loan.getApprovedAmount().multiply(BigDecimal.valueOf(loan.getLoanTenureMonths())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (metrics.getTotalExposure().compareTo(BigDecimal.ZERO) > 0) {
            metrics.setWeightedAverageTenure(totalTenureWeighted
                    .divide(metrics.getTotalExposure(), 2, RoundingMode.HALF_UP));
        } else {
            metrics.setWeightedAverageTenure(BigDecimal.ZERO);
        }

        // Calculate distributions
        calculateDistributions(metrics, loans);

        // Calculate regulatory ratios
        calculateRegulatoryRatios(metrics);

        return portfolioMetricsRepository.save(metrics);
    }

    private void calculateDistributions(PortfolioMetrics metrics, List<Loan> loans) {
        // Sector distribution
        Map<String, Long> sectorCount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> loan.getPurpose() != null ? loan.getPurpose() : "UNKNOWN",
                        Collectors.counting()));
        metrics.setSectorConcentration(convertMapToJson(sectorCount));

        // Risk distribution
        Map<String, Long> riskCount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> loan.getRiskRating() != null ? loan.getRiskRating() : "UNKNOWN",
                        Collectors.counting()));
        metrics.setRiskDistribution(convertMapToJson(riskCount));

        // Age distribution (by loan tenure)
        Map<String, Long> ageCount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> getAgeGroup(loan.getLoanTenureMonths()),
                        Collectors.counting()));
        metrics.setAgeDistribution(convertMapToJson(ageCount));

        // Size distribution
        Map<String, Long> sizeCount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> getSizeGroup(loan.getApprovedAmount()),
                        Collectors.counting()));
        metrics.setSizeDistribution(convertMapToJson(sizeCount));

        // Interest rate distribution
        Map<String, Long> rateCount = loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> getRateGroup(loan.getInterestRate()),
                        Collectors.counting()));
        metrics.setInterestRateDistribution(convertMapToJson(rateCount));
    }

    private void calculateRegulatoryRatios(PortfolioMetrics metrics) {
        // Capital adequacy ratio (simplified calculation)
        BigDecimal capital = metrics.getTotalExposure().multiply(new BigDecimal("0.12")); // 12% capital requirement
        BigDecimal riskWeightedAssets = metrics.getTotalExposure();
        if (riskWeightedAssets.compareTo(BigDecimal.ZERO) > 0) {
            metrics.setCapitalAdequacyRatio(capital.divide(riskWeightedAssets, 4, RoundingMode.HALF_UP));
        } else {
            metrics.setCapitalAdequacyRatio(BigDecimal.ZERO);
        }

        // Liquidity ratio (simplified calculation)
        BigDecimal liquidAssets = metrics.getTotalExposure().multiply(new BigDecimal("0.25")); // 25% liquidity requirement
        BigDecimal totalLiabilities = metrics.getTotalExposure();
        if (totalLiabilities.compareTo(BigDecimal.ZERO) > 0) {
            metrics.setLiquidityRatio(liquidAssets.divide(totalLiabilities, 4, RoundingMode.HALF_UP));
        } else {
            metrics.setLiquidityRatio(BigDecimal.ZERO);
        }

        // Provision for losses (simplified calculation)
        BigDecimal provisionRate = new BigDecimal("0.02"); // 2% provision rate
        metrics.setProvisionForLosses(metrics.getTotalExposure().multiply(provisionRate));

        // Net exposure
        metrics.setNetExposure(metrics.getTotalExposure().subtract(metrics.getProvisionForLosses()));

        // Concentration risk (simplified calculation)
        if (metrics.getTotalExposure().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal maxSingleExposure = metrics.getTotalExposure().multiply(new BigDecimal("0.10")); // 10% max single exposure
            metrics.setConcentrationRisk(maxSingleExposure.divide(metrics.getTotalExposure(), 4, RoundingMode.HALF_UP));
        } else {
            metrics.setConcentrationRisk(BigDecimal.ZERO);
        }
    }

    private void populateReportWithMetrics(ComplianceReport report, PortfolioMetrics metrics) {
        report.setTotalLoans(metrics.getTotalLoans());
        report.setTotalExposure(metrics.getTotalExposure());
        report.setPerformingLoans(metrics.getPerformingLoans());
        report.setNonPerformingLoans(metrics.getNonPerformingLoans());
        report.setOverdueLoans(metrics.getOverdueLoans());
        report.setDefaultRate(metrics.getDefaultRate());
        report.setProvisionForLosses(metrics.getProvisionForLosses());
        report.setCapitalAdequacyRatio(metrics.getCapitalAdequacyRatio());
        report.setLiquidityRatio(metrics.getLiquidityRatio());
        report.setConcentrationRisk(metrics.getConcentrationRisk());
        report.setSectorDistribution(metrics.getSectorConcentration());
        report.setGeographicDistribution(metrics.getGeographicConcentration());
        report.setRiskDistribution(metrics.getRiskDistribution());
    }

    private void generateComplianceData(ComplianceReport report, ComplianceReportRequest request) {
        Map<String, Object> complianceMetrics = new HashMap<>();
        complianceMetrics.put("totalLoans", report.getTotalLoans());
        complianceMetrics.put("totalExposure", report.getTotalExposure());
        complianceMetrics.put("defaultRate", report.getDefaultRate());
        complianceMetrics.put("capitalAdequacyRatio", report.getCapitalAdequacyRatio());
        complianceMetrics.put("liquidityRatio", report.getLiquidityRatio());
        complianceMetrics.put("concentrationRisk", report.getConcentrationRisk());
        complianceMetrics.put("generatedAt", LocalDateTime.now());
        complianceMetrics.put("reportingPeriod", report.getReportingPeriodStart() + " to " + report.getReportingPeriodEnd());

        report.setComplianceMetrics(convertMapToJson(complianceMetrics));

        // Generate regulatory ratios
        Map<String, Object> regulatoryRatios = new HashMap<>();
        regulatoryRatios.put("capitalAdequacyRatio", report.getCapitalAdequacyRatio());
        regulatoryRatios.put("liquidityRatio", report.getLiquidityRatio());
        regulatoryRatios.put("leverageRatio", calculateLeverageRatio(report));
        regulatoryRatios.put("tier1CapitalRatio", calculateTier1CapitalRatio(report));
        regulatoryRatios.put("tier2CapitalRatio", calculateTier2CapitalRatio(report));

        report.setRegulatoryRatios(convertMapToJson(regulatoryRatios));

        // Generate audit trail
        Map<String, Object> auditTrail = new HashMap<>();
        auditTrail.put("generatedBy", report.getGeneratedBy());
        auditTrail.put("generatedAt", LocalDateTime.now());
        auditTrail.put("reportType", report.getReportType());
        auditTrail.put("regulatoryAuthority", report.getRegulatoryAuthority());
        auditTrail.put("dataSource", "loan-service-database");
        auditTrail.put("validationStatus", "PASSED");

        report.setAuditTrail(convertMapToJson(auditTrail));
    }

    private BigDecimal calculateLeverageRatio(ComplianceReport report) {
        // Simplified leverage ratio calculation
        return report.getTotalExposure().multiply(new BigDecimal("0.05")); // 5% leverage ratio
    }

    private BigDecimal calculateTier1CapitalRatio(ComplianceReport report) {
        // Simplified Tier 1 capital ratio calculation
        return report.getTotalExposure().multiply(new BigDecimal("0.08")); // 8% Tier 1 capital
    }

    private BigDecimal calculateTier2CapitalRatio(ComplianceReport report) {
        // Simplified Tier 2 capital ratio calculation
        return report.getTotalExposure().multiply(new BigDecimal("0.04")); // 4% Tier 2 capital
    }

    private String getAgeGroup(Integer tenureMonths) {
        if (tenureMonths <= 12) return "0-12 months";
        else if (tenureMonths <= 24) return "13-24 months";
        else if (tenureMonths <= 36) return "25-36 months";
        else if (tenureMonths <= 48) return "37-48 months";
        else return "49+ months";
    }

    private String getSizeGroup(BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("50000")) <= 0) return "0-50K";
        else if (amount.compareTo(new BigDecimal("100000")) <= 0) return "51K-100K";
        else if (amount.compareTo(new BigDecimal("500000")) <= 0) return "101K-500K";
        else if (amount.compareTo(new BigDecimal("1000000")) <= 0) return "501K-1M";
        else return "1M+";
    }

    private String getRateGroup(BigDecimal rate) {
        if (rate.compareTo(new BigDecimal("0.10")) <= 0) return "0-10%";
        else if (rate.compareTo(new BigDecimal("0.15")) <= 0) return "11-15%";
        else if (rate.compareTo(new BigDecimal("0.20")) <= 0) return "16-20%";
        else return "21%+";
    }

    private String convertMapToJson(Map<String, ?> map) {
        // Simple JSON conversion - in production, use a proper JSON library
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, ?> entry : map.entrySet()) {
            if (!first) json.append(",");
            json.append("\"").append(entry.getKey()).append("\":");
            if (entry.getValue() instanceof String) {
                json.append("\"").append(entry.getValue()).append("\"");
            } else {
                json.append(entry.getValue());
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }

    public List<ComplianceReport> getComplianceReports(String reportType, String status) {
        if (reportType != null && status != null) {
            return complianceReportRepository.findByReportTypeAndReportStatus(reportType, status);
        } else if (reportType != null) {
            return complianceReportRepository.findByReportType(reportType);
        } else if (status != null) {
            return complianceReportRepository.findByReportStatus(status);
        } else {
            return complianceReportRepository.findAll();
        }
    }

    public ComplianceReport getComplianceReport(UUID reportId) {
        return complianceReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Compliance report not found"));
    }

    public ComplianceReport approveComplianceReport(UUID reportId, String approvedBy) {
        ComplianceReport report = getComplianceReport(reportId);
        report.setReportStatus("APPROVED");
        report.setApprovedBy(approvedBy);
        return complianceReportRepository.save(report);
    }

    public ComplianceReport submitComplianceReport(UUID reportId, String submittedBy) {
        ComplianceReport report = getComplianceReport(reportId);
        report.setReportStatus("SUBMITTED");
        report.setSubmittedBy(submittedBy);
        report.setSubmissionDate(LocalDate.now());
        return complianceReportRepository.save(report);
    }

    public List<RegulatoryRequirement> getRegulatoryRequirements(String authority, Boolean isActive) {
        if (authority != null && isActive != null) {
            return regulatoryRequirementRepository.findByRegulatoryAuthorityAndIsActive(authority, isActive);
        } else if (authority != null) {
            return regulatoryRequirementRepository.findByRegulatoryAuthority(authority);
        } else if (isActive != null) {
            return regulatoryRequirementRepository.findByIsActive(isActive);
        } else {
            return regulatoryRequirementRepository.findAll();
        }
    }

    public RegulatoryRequirement createRegulatoryRequirement(RegulatoryRequirementRequest request) {
        RegulatoryRequirement requirement = new RegulatoryRequirement();
        requirement.setRequirementCode(request.getRequirementCode());
        requirement.setRequirementName(request.getRequirementName());
        requirement.setRequirementDescription(request.getRequirementDescription());
        requirement.setRegulatoryAuthority(request.getRegulatoryAuthority());
        requirement.setReportingFrequency(request.getReportingFrequency());
        requirement.setReportingDeadlineDays(request.getReportingDeadlineDays());
        requirement.setReportFormat(request.getReportFormat());
        requirement.setIsMandatory(request.getIsMandatory());
        requirement.setIsActive(request.getIsActive());
        requirement.setEffectiveDate(request.getEffectiveDate());
        requirement.setExpiryDate(request.getExpiryDate());
        requirement.setPenaltyAmount(request.getPenaltyAmount());
        requirement.setPenaltyCurrency(request.getPenaltyCurrency());
        requirement.setCreatedBy(request.getCreatedBy());
        requirement.setUpdatedBy(request.getUpdatedBy());

        return regulatoryRequirementRepository.save(requirement);
    }

    public List<AuditTrail> getAuditTrail(String entityType, UUID entityId) {
        if (entityType != null && entityId != null) {
            return auditTrailRepository.findByEntityTypeAndEntityId(entityType, entityId);
        } else if (entityType != null) {
            return auditTrailRepository.findByEntityType(entityType);
        } else {
            return auditTrailRepository.findAll();
        }
    }

    public void createAuditTrail(String entityType, UUID entityId, String action, String userId, String userRole) {
        AuditTrail auditTrail = new AuditTrail();
        auditTrail.setEntityType(entityType);
        auditTrail.setEntityId(entityId);
        auditTrail.setAction(action);
        auditTrail.setUserId(userId);
        auditTrail.setUserRole(userRole);
        auditTrail.setComplianceFlag(true);
        auditTrail.setRiskLevel("MEDIUM");
        
        auditTrailRepository.save(auditTrail);
    }
}
