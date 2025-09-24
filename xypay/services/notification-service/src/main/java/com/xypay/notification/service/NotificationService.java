package com.xypay.notification.service;

import com.xypay.notification.dto.NotificationRequest;
import com.xypay.notification.domain.Notification;
import com.xypay.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Map<String, Object> sendNotification(NotificationRequest request) {
        Notification notification = createNotification(request);
        notification = notificationRepository.save(notification);

        // Send based on type
        switch (request.getType().toUpperCase()) {
            case "EMAIL":
                sendEmail(request);
                break;
            case "SMS":
                sendSMS(request);
                break;
            case "PUSH":
                sendPushNotification(request);
                break;
            default:
                throw new RuntimeException("Unsupported notification type: " + request.getType());
        }

        // Update notification status
        notification.setStatus("SENT");
        notification.setSentAt(LocalDateTime.now());
        notificationRepository.save(notification);

        // Publish notification event
        publishNotificationEvent("NOTIFICATION_SENT", notification);

        Map<String, Object> result = new HashMap<>();
        result.put("notificationId", notification.getId());
        return result;
    }

    public Map<String, Object> sendEmail(NotificationRequest request) {
        // Simulate email sending
        System.out.println("Sending email to: " + request.getRecipient());
        System.out.println("Subject: " + request.getSubject());
        System.out.println("Message: " + request.getMessage());

        Map<String, Object> result = new HashMap<>();
        result.put("status", "EMAIL_SENT");
        result.put("recipient", request.getRecipient());
        return result;
    }

    public Map<String, Object> sendSMS(NotificationRequest request) {
        // Simulate SMS sending
        System.out.println("Sending SMS to: " + request.getRecipient());
        System.out.println("Message: " + request.getMessage());

        Map<String, Object> result = new HashMap<>();
        result.put("status", "SMS_SENT");
        result.put("recipient", request.getRecipient());
        return result;
    }

    public Map<String, Object> sendPushNotification(NotificationRequest request) {
        // Simulate push notification sending
        System.out.println("Sending push notification to user: " + request.getUserId());
        System.out.println("Message: " + request.getMessage());

        Map<String, Object> result = new HashMap<>();
        result.put("status", "PUSH_SENT");
        result.put("userId", request.getUserId());
        return result;
    }

    public Notification getNotification(UUID notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
    }

    public List<Notification> getUserNotifications(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    private Notification createNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setType(request.getType());
        notification.setSubject(request.getSubject());
        notification.setMessage(request.getMessage());
        notification.setRecipient(request.getRecipient());
        notification.setTemplateId(request.getTemplateId());
        notification.setPriority(request.getPriority());
        notification.setChannel(request.getChannel());
        notification.setStatus("PENDING");
        notification.setCreatedAt(LocalDateTime.now());
        return notification;
    }

    private void publishNotificationEvent(String eventType, Notification notification) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("notification", notification);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "notification-service");

            kafkaTemplate.send("notification-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish notification event: " + e.getMessage());
        }
    }
}
