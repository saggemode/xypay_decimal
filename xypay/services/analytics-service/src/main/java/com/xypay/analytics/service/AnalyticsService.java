package com.xypay.analytics.service;

import com.xypay.analytics.dto.ReportRequest;
import com.xypay.analytics.domain.AnalyticsReport;
import com.xypay.analytics.repository.AnalyticsReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AnalyticsService {

    @Autowired
    private AnalyticsReportRepository analyticsReportRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Transaction metrics
        Map<String, Object> transactionMetrics = getTransactionMetrics();
        dashboard.put("transactions", transactionMetrics);
        
        // Customer metrics
        Map<String, Object> customerMetrics = getCustomerMetrics();
        dashboard.put("customers", customerMetrics);
        
        // Account metrics
        Map<String, Object> accountMetrics = getAccountMetrics();
        dashboard.put("accounts", accountMetrics);
        
        // Financial summary
        Map<String, Object> financialSummary = new HashMap<>();
        financialSummary.put("totalAssets", new BigDecimal("10000000.00"));
        financialSummary.put("totalLiabilities", new BigDecimal("8000000.00"));
        financialSummary.put("netWorth", new BigDecimal("2000000.00"));
        financialSummary.put("lastUpdated", LocalDateTime.now());
        dashboard.put("financial", financialSummary);
        
        dashboard.put("generatedAt", LocalDateTime.now());
        
        return dashboard;
    }

    public Map<String, Object> generateReport(ReportRequest request) {
        AnalyticsReport report = new AnalyticsReport();
        report.setReportType(request.getReportType());
        report.setFromDate(request.getFromDate());
        report.setToDate(request.getToDate());
        report.setFormat(request.getFormat());
        report.setGroupBy(request.getGroupBy());
        report.setStatus("GENERATING");
        report.setCreatedAt(LocalDateTime.now());

        report = analyticsReportRepository.save(report);

        // Simulate report generation
        Map<String, Object> reportData = new HashMap<>();
        reportData.put("reportId", report.getId());
        reportData.put("reportType", request.getReportType());
        reportData.put("period", request.getFromDate() + " to " + request.getToDate());
        reportData.put("totalRecords", 1500);
        reportData.put("generatedAt", LocalDateTime.now());

        // Update report status
        report.setStatus("COMPLETED");
        report.setData(reportData.toString());
        analyticsReportRepository.save(report);

        // Publish report generated event
        publishAnalyticsEvent("REPORT_GENERATED", report);

        return reportData;
    }

    public AnalyticsReport getReport(UUID reportId) {
        return analyticsReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
    }

    public Map<String, Object> getTransactionMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalTransactions", 15420);
        metrics.put("totalVolume", new BigDecimal("25000000.00"));
        metrics.put("averageTransactionValue", new BigDecimal("1621.50"));
        metrics.put("successfulTransactions", 15200);
        metrics.put("failedTransactions", 220);
        metrics.put("successRate", 98.57);
        metrics.put("lastUpdated", LocalDateTime.now());
        return metrics;
    }

    public Map<String, Object> getCustomerMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalCustomers", 5420);
        metrics.put("activeCustomers", 5100);
        metrics.put("newCustomersThisMonth", 150);
        metrics.put("kycVerifiedCustomers", 4800);
        metrics.put("kycPendingCustomers", 320);
        metrics.put("kycVerificationRate", 88.5);
        metrics.put("lastUpdated", LocalDateTime.now());
        return metrics;
    }

    public Map<String, Object> getAccountMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalAccounts", 10840);
        metrics.put("activeAccounts", 10200);
        metrics.put("savingsAccounts", 6500);
        metrics.put("currentAccounts", 3200);
        metrics.put("fixedDepositAccounts", 1140);
        metrics.put("totalDeposits", new BigDecimal("45000000.00"));
        metrics.put("averageAccountBalance", new BigDecimal("4147.06"));
        metrics.put("lastUpdated", LocalDateTime.now());
        return metrics;
    }

    public Map<String, Object> getTransactionTrends(String period) {
        Map<String, Object> trends = new HashMap<>();
        
        // Simulate trend data based on period
        List<Map<String, Object>> trendData = new ArrayList<>();
        
        if ("DAILY".equals(period)) {
            for (int i = 6; i >= 0; i--) {
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", LocalDateTime.now().minusDays(i).toLocalDate());
                dayData.put("transactions", 200 + (i * 50));
                dayData.put("volume", new BigDecimal(500000 + (i * 100000)));
                trendData.add(dayData);
            }
        } else if ("WEEKLY".equals(period)) {
            for (int i = 3; i >= 0; i--) {
                Map<String, Object> weekData = new HashMap<>();
                weekData.put("week", "Week " + (4 - i));
                weekData.put("transactions", 1200 + (i * 200));
                weekData.put("volume", new BigDecimal(3000000 + (i * 500000)));
                trendData.add(weekData);
            }
        } else { // MONTHLY
            for (int i = 11; i >= 0; i--) {
                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", LocalDateTime.now().minusMonths(i).getMonth().name());
                monthData.put("transactions", 5000 + (i * 500));
                monthData.put("volume", new BigDecimal(12000000 + (i * 1000000)));
                trendData.add(monthData);
            }
        }
        
        trends.put("period", period);
        trends.put("data", trendData);
        trends.put("generatedAt", LocalDateTime.now());
        
        return trends;
    }

    private void publishAnalyticsEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "analytics-service");

            kafkaTemplate.send("analytics-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish analytics event: " + e.getMessage());
        }
    }
}
