package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerAuthenticationDTO {
    
    private String id;
    private String customerId;
    private String corporateCustomerId;
    private String username;
    private String status;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;
    private Integer failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime passwordChangedAt;
    private LocalDateTime passwordExpiresAt;
    private Boolean twoFactorEnabled;
    private String twoFactorSecret;
    private String backupCodes;
    private Boolean biometricEnabled;
    private String deviceFingerprint;
    private Integer sessionTimeoutMinutes;
    private Integer maxConcurrentSessions;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
