package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioMetricsRequest {

    @NotNull(message = "Calculation date is required")
    private LocalDate calculationDate;

    private List<String> loanTypes; // Filter by loan types

    private List<String> riskCategories; // Filter by risk categories

    private List<String> sectors; // Filter by sectors

    private List<String> geographicRegions; // Filter by regions

    private String statusFilter; // ALL, ACTIVE, COMPLETED, DEFAULTED

    private Boolean includeProjections = false;

    private Integer projectionMonths = 12;

    private String calculationMethod = "STANDARD"; // STANDARD, CONSERVATIVE, AGGRESSIVE

    private Boolean includeStressTesting = false;

    private String stressScenarios; // JSON array of stress scenarios

    private Boolean includeBenchmarks = false;

    private String benchmarkData; // JSON

    private Boolean includeComparisons = false;

    private String comparisonPeriods; // JSON array of periods

    private String customMetrics; // JSON array of custom metrics

    private String groupingCriteria; // JSON

    private String sortingCriteria; // JSON

    private Boolean includeCharts = true;

    private Boolean includeTrends = true;

    private Boolean includeForecasts = false;
}
