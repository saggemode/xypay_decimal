package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "customer_authentication",
    indexes = {
        @Index(name = "idx_auth_customer", columnList = "customer_id"),
        @Index(name = "idx_auth_corporate", columnList = "corporate_customer_id"),
        @Index(name = "idx_auth_username", columnList = "username"),
        @Index(name = "idx_auth_status", columnList = "status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CustomerAuthentication extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corporate_customer_id")
    private CorporateCustomer corporateCustomer;

    @Column(name = "username", length = 100, nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Column(name = "salt", length = 255)
    private String salt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private AuthStatus status = AuthStatus.ACTIVE;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Column(name = "password_expires_at")
    private LocalDateTime passwordExpiresAt;

    @Column(name = "two_factor_enabled")
    private Boolean twoFactorEnabled = false;

    @Column(name = "two_factor_secret", length = 255)
    private String twoFactorSecret;

    @Column(name = "backup_codes", columnDefinition = "TEXT")
    private String backupCodes; // JSON array of backup codes

    @Column(name = "biometric_enabled")
    private Boolean biometricEnabled = false;

    @Column(name = "device_fingerprint", length = 255)
    private String deviceFingerprint;

    @Column(name = "session_timeout_minutes")
    private Integer sessionTimeoutMinutes = 30;

    @Column(name = "max_concurrent_sessions")
    private Integer maxConcurrentSessions = 3;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum AuthStatus {
        ACTIVE, INACTIVE, LOCKED, SUSPENDED, EXPIRED
    }
}
