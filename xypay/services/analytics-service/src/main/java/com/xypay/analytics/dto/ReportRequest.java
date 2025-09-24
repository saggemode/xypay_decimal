package com.xypay.analytics.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ReportRequest {
    private String reportType; // TRANSACTION, CUSTOMER, ACCOUNT, FINANCIAL
    private LocalDate fromDate;
    private LocalDate toDate;
    private List<String> filters;
    private String format; // JSON, CSV, PDF
    private String groupBy; // DAILY, WEEKLY, MONTHLY
}
