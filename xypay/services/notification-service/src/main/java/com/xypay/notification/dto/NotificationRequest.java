package com.xypay.notification.dto;

import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class NotificationRequest {
    private UUID userId;
    private String type; // EMAIL, SMS, PUSH, IN_APP
    private String subject;
    private String message;
    private String recipient;
    private String templateId;
    private Map<String, Object> templateData;
    private String priority = "NORMAL"; // HIGH, NORMAL, LOW
    private String channel;
}
