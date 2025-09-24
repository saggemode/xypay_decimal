package com.xypay.loan.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "compliance")
public class ComplianceConfiguration {

    private Regulatory regulatory = new Regulatory();
    private Reporting reporting = new Reporting();
    private Audit audit = new Audit();
    private Risk risk = new Risk();

    public static class Regulatory {
        private Map<String, BigDecimal> capitalAdequacyRatios;
        private Map<String, BigDecimal> liquidityRatios;
        private Map<String, Integer> reportingDeadlines;
        private List<String> mandatoryReports;
        private Map<String, BigDecimal> penaltyRates;

        // Getters and setters
        public Map<String, BigDecimal> getCapitalAdequacyRatios() { return capitalAdequacyRatios; }
        public void setCapitalAdequacyRatios(Map<String, BigDecimal> capitalAdequacyRatios) { this.capitalAdequacyRatios = capitalAdequacyRatios; }
        
        public Map<String, BigDecimal> getLiquidityRatios() { return liquidityRatios; }
        public void setLiquidityRatios(Map<String, BigDecimal> liquidityRatios) { this.liquidityRatios = liquidityRatios; }
        
        public Map<String, Integer> getReportingDeadlines() { return reportingDeadlines; }
        public void setReportingDeadlines(Map<String, Integer> reportingDeadlines) { this.reportingDeadlines = reportingDeadlines; }
        
        public List<String> getMandatoryReports() { return mandatoryReports; }
        public void setMandatoryReports(List<String> mandatoryReports) { this.mandatoryReports = mandatoryReports; }
        
        public Map<String, BigDecimal> getPenaltyRates() { return penaltyRates; }
        public void setPenaltyRates(Map<String, BigDecimal> penaltyRates) { this.penaltyRates = penaltyRates; }
    }

    public static class Reporting {
        private String defaultFormat = "PDF";
        private String defaultFrequency = "MONTHLY";
        private Integer retentionDays = 2555; // 7 years
        private Boolean autoGeneration = true;
        private Map<String, String> reportTemplates;
        private List<String> supportedFormats;

        // Getters and setters
        public String getDefaultFormat() { return defaultFormat; }
        public void setDefaultFormat(String defaultFormat) { this.defaultFormat = defaultFormat; }
        
        public String getDefaultFrequency() { return defaultFrequency; }
        public void setDefaultFrequency(String defaultFrequency) { this.defaultFrequency = defaultFrequency; }
        
        public Integer getRetentionDays() { return retentionDays; }
        public void setRetentionDays(Integer retentionDays) { this.retentionDays = retentionDays; }
        
        public Boolean getAutoGeneration() { return autoGeneration; }
        public void setAutoGeneration(Boolean autoGeneration) { this.autoGeneration = autoGeneration; }
        
        public Map<String, String> getReportTemplates() { return reportTemplates; }
        public void setReportTemplates(Map<String, String> reportTemplates) { this.reportTemplates = reportTemplates; }
        
        public List<String> getSupportedFormats() { return supportedFormats; }
        public void setSupportedFormats(List<String> supportedFormats) { this.supportedFormats = supportedFormats; }
    }

    public static class Audit {
        private Boolean enableAuditTrail = true;
        private Integer retentionDays = 2555; // 7 years
        private List<String> auditableEntities;
        private Map<String, String> auditLevels;
        private Boolean realTimeAudit = true;

        // Getters and setters
        public Boolean getEnableAuditTrail() { return enableAuditTrail; }
        public void setEnableAuditTrail(Boolean enableAuditTrail) { this.enableAuditTrail = enableAuditTrail; }
        
        public Integer getRetentionDays() { return retentionDays; }
        public void setRetentionDays(Integer retentionDays) { this.retentionDays = retentionDays; }
        
        public List<String> getAuditableEntities() { return auditableEntities; }
        public void setAuditableEntities(List<String> auditableEntities) { this.auditableEntities = auditableEntities; }
        
        public Map<String, String> getAuditLevels() { return auditLevels; }
        public void setAuditLevels(Map<String, String> auditLevels) { this.auditLevels = auditLevels; }
        
        public Boolean getRealTimeAudit() { return realTimeAudit; }
        public void setRealTimeAudit(Boolean realTimeAudit) { this.realTimeAudit = realTimeAudit; }
    }

    public static class Risk {
        private BigDecimal maxConcentrationRisk = new BigDecimal("0.10"); // 10%
        private BigDecimal maxDefaultRate = new BigDecimal("0.05"); // 5%
        private BigDecimal minCapitalAdequacyRatio = new BigDecimal("0.12"); // 12%
        private BigDecimal minLiquidityRatio = new BigDecimal("0.25"); // 25%
        private Map<String, BigDecimal> sectorLimits;
        private Map<String, BigDecimal> geographicLimits;

        // Getters and setters
        public BigDecimal getMaxConcentrationRisk() { return maxConcentrationRisk; }
        public void setMaxConcentrationRisk(BigDecimal maxConcentrationRisk) { this.maxConcentrationRisk = maxConcentrationRisk; }
        
        public BigDecimal getMaxDefaultRate() { return maxDefaultRate; }
        public void setMaxDefaultRate(BigDecimal maxDefaultRate) { this.maxDefaultRate = maxDefaultRate; }
        
        public BigDecimal getMinCapitalAdequacyRatio() { return minCapitalAdequacyRatio; }
        public void setMinCapitalAdequacyRatio(BigDecimal minCapitalAdequacyRatio) { this.minCapitalAdequacyRatio = minCapitalAdequacyRatio; }
        
        public BigDecimal getMinLiquidityRatio() { return minLiquidityRatio; }
        public void setMinLiquidityRatio(BigDecimal minLiquidityRatio) { this.minLiquidityRatio = minLiquidityRatio; }
        
        public Map<String, BigDecimal> getSectorLimits() { return sectorLimits; }
        public void setSectorLimits(Map<String, BigDecimal> sectorLimits) { this.sectorLimits = sectorLimits; }
        
        public Map<String, BigDecimal> getGeographicLimits() { return geographicLimits; }
        public void setGeographicLimits(Map<String, BigDecimal> geographicLimits) { this.geographicLimits = geographicLimits; }
    }

    // Getters and setters
    public Regulatory getRegulatory() { return regulatory; }
    public void setRegulatory(Regulatory regulatory) { this.regulatory = regulatory; }
    
    public Reporting getReporting() { return reporting; }
    public void setReporting(Reporting reporting) { this.reporting = reporting; }
    
    public Audit getAudit() { return audit; }
    public void setAudit(Audit audit) { this.audit = audit; }
    
    public Risk getRisk() { return risk; }
    public void setRisk(Risk risk) { this.risk = risk; }
}
