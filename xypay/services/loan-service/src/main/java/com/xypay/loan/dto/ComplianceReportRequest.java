package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceReportRequest {

    @NotBlank(message = "Report type is required")
    private String reportType; // REGULATORY, INTERNAL, AUDIT, RISK, PORTFOLIO

    @NotBlank(message = "Report name is required")
    private String reportName;

    private String reportDescription;

    @NotNull(message = "Reporting period start is required")
    private LocalDate reportingPeriodStart;

    @NotNull(message = "Reporting period end is required")
    private LocalDate reportingPeriodEnd;

    private String regulatoryAuthority; // CBN, SEC, NDIC, etc.

    @NotBlank(message = "Reporting frequency is required")
    private String reportingFrequency; // DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUALLY

    private LocalDate dueDate;

    private String fileFormat = "PDF"; // PDF, EXCEL, CSV, XML

    private Boolean isAutomated = false;

    private String generatedBy;

    private List<String> includeMetrics;

    private List<String> includeSections;

    private String filterCriteria; // JSON

    private String groupingCriteria; // JSON

    private String sortingCriteria; // JSON

    private Boolean includeCharts = true;

    private Boolean includeSummary = true;

    private Boolean includeDetails = true;

    private String templateId;

    private String customFields; // JSON
}
