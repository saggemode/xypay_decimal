package com.xypay.loan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendComplianceViolationAlert(Map<String, Object> complianceStatus) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "COMPLIANCE_VIOLATION");
            notification.put("severity", "HIGH");
            notification.put("timestamp", LocalDateTime.now());
            notification.put("data", complianceStatus);
            notification.put("message", "Compliance violations detected in loan portfolio");
            
            kafkaTemplate.send("compliance-alerts", notification);
            
            // Also log the violation
            System.err.println("COMPLIANCE VIOLATION ALERT: " + complianceStatus);
            
        } catch (Exception e) {
            System.err.println("Failed to send compliance violation alert: " + e.getMessage());
        }
    }

    public void sendComplianceWarningAlert(Map<String, Object> warnings) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "COMPLIANCE_WARNING");
            notification.put("severity", "MEDIUM");
            notification.put("timestamp", LocalDateTime.now());
            notification.put("data", warnings);
            notification.put("message", "Compliance warnings detected in loan portfolio");
            
            kafkaTemplate.send("compliance-alerts", notification);
            
            // Also log the warning
            System.out.println("COMPLIANCE WARNING ALERT: " + warnings);
            
        } catch (Exception e) {
            System.err.println("Failed to send compliance warning alert: " + e.getMessage());
        }
    }

    public void sendReportGeneratedNotification(String reportType, String reportId) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "REPORT_GENERATED");
            notification.put("severity", "INFO");
            notification.put("timestamp", LocalDateTime.now());
            notification.put("data", Map.of(
                "reportType", reportType,
                "reportId", reportId
            ));
            notification.put("message", "Compliance report generated successfully");
            
            kafkaTemplate.send("compliance-notifications", notification);
            
        } catch (Exception e) {
            System.err.println("Failed to send report generated notification: " + e.getMessage());
        }
    }

    public void sendReportDueNotification(String reportType, String dueDate) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "REPORT_DUE");
            notification.put("severity", "MEDIUM");
            notification.put("timestamp", LocalDateTime.now());
            notification.put("data", Map.of(
                "reportType", reportType,
                "dueDate", dueDate
            ));
            notification.put("message", "Compliance report due for submission");
            
            kafkaTemplate.send("compliance-notifications", notification);
            
        } catch (Exception e) {
            System.err.println("Failed to send report due notification: " + e.getMessage());
        }
    }

    public void sendAuditTrailNotification(String entityType, String action, String userId) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "AUDIT_TRAIL");
            notification.put("severity", "INFO");
            notification.put("timestamp", LocalDateTime.now());
            notification.put("data", Map.of(
                "entityType", entityType,
                "action", action,
                "userId", userId
            ));
            notification.put("message", "Audit trail entry created");
            
            kafkaTemplate.send("audit-notifications", notification);
            
        } catch (Exception e) {
            System.err.println("Failed to send audit trail notification: " + e.getMessage());
        }
    }
}
