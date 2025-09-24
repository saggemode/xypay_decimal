package com.xypay.notification.controller;

import com.xypay.notification.dto.NotificationRequest;
import com.xypay.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<?> sendNotification(@RequestBody NotificationRequest request) {
        try {
            var result = notificationService.sendNotification(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "notificationId", result.get("notificationId"),
                "message", "Notification sent successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/email")
    public ResponseEntity<?> sendEmail(@RequestBody NotificationRequest request) {
        try {
            var result = notificationService.sendEmail(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Email sent successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/sms")
    public ResponseEntity<?> sendSMS(@RequestBody NotificationRequest request) {
        try {
            var result = notificationService.sendSMS(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "SMS sent successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/push")
    public ResponseEntity<?> sendPushNotification(@RequestBody NotificationRequest request) {
        try {
            var result = notificationService.sendPushNotification(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Push notification sent successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<?> getNotification(@PathVariable UUID notificationId) {
        try {
            var notification = notificationService.getNotification(notificationId);
            return ResponseEntity.ok(notification);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserNotifications(@PathVariable UUID userId) {
        try {
            var notifications = notificationService.getUserNotifications(userId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "notifications", notifications
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "Notification Service is healthy"));
    }
}
