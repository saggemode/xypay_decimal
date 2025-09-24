package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "customer_sessions",
    indexes = {
        @Index(name = "idx_session_customer", columnList = "customer_id"),
        @Index(name = "idx_session_corporate", columnList = "corporate_customer_id"),
        @Index(name = "idx_session_token", columnList = "session_token"),
        @Index(name = "idx_session_status", columnList = "status"),
        @Index(name = "idx_session_expires", columnList = "expires_at")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CustomerSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corporate_customer_id")
    private CorporateCustomer corporateCustomer;

    @Column(name = "session_token", length = 500, nullable = false, unique = true)
    private String sessionToken;

    @Column(name = "refresh_token", length = 500)
    private String refreshToken;

    @Column(name = "device_id", length = 255)
    private String deviceId;

    @Column(name = "device_type", length = 50)
    private String deviceType; // WEB, MOBILE, API

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(name = "is_secure")
    private Boolean isSecure = true;

    @Column(name = "two_factor_verified")
    private Boolean twoFactorVerified = false;

    @Column(name = "biometric_verified")
    private Boolean biometricVerified = false;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum SessionStatus {
        ACTIVE, EXPIRED, REVOKED, SUSPENDED
    }
}
