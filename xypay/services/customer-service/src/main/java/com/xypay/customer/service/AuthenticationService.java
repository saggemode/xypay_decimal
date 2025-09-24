package com.xypay.customer.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.CustomerAuthenticationDTO;
import com.xypay.common.entity.Customer;
import com.xypay.common.entity.CorporateCustomer;
import com.xypay.common.entity.CustomerAuthentication;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.common.entity.CustomerSession;
import com.xypay.customer.repository.CustomerRepository;
import com.xypay.customer.repository.CorporateCustomerRepository;
import com.xypay.customer.repository.CustomerAuthenticationRepository;
import com.xypay.customer.repository.CustomerSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    private final CustomerRepository customerRepository;
    private final CorporateCustomerRepository corporateCustomerRepository;
    private final CustomerAuthenticationRepository authenticationRepository;
    private final CustomerSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerLifecycleService lifecycleService;

    public ApiResponse<CustomerAuthenticationDTO> createAuthentication(UUID customerId, UUID corporateCustomerId, 
            String username, String password) {
        try {
            // Validate input
            if ((customerId == null && corporateCustomerId == null) || username == null || password == null) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Missing required parameters");
            }

            // Check if username already exists
            if (authenticationRepository.findByUsername(username).isPresent()) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Username already exists");
            }

            // Create authentication
            CustomerAuthentication authentication = new CustomerAuthentication();
            
            if (customerId != null) {
                Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
                authentication.setCustomer(customer);
            }
            
            if (corporateCustomerId != null) {
                CorporateCustomer corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId)
                    .orElseThrow(() -> new RuntimeException("Corporate customer not found"));
                authentication.setCorporateCustomer(corporateCustomer);
            }
            
            authentication.setUsername(username);
            authentication.setPasswordHash(passwordEncoder.encode(password));
            authentication.setSalt(UUID.randomUUID().toString());
            authentication.setStatus(CustomerAuthentication.AuthStatus.ACTIVE);
            authentication.setPasswordChangedAt(LocalDateTime.now());
            authentication.setPasswordExpiresAt(LocalDateTime.now().plusDays(90));
            
            CustomerAuthentication savedAuth = authenticationRepository.save(authentication);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                customerId,
                corporateCustomerId,
                CustomerLifecycleEvent.EventType.LOGIN_SUCCESSFUL,
                "Authentication created successfully",
                null,
                "ACTIVE",
                "SYSTEM",
                "Authentication creation",
                false,
                false
            );
            
            CustomerAuthenticationDTO dto = mapToDTO(savedAuth);
            return ApiResponse.success(dto, "Authentication created successfully");
            
        } catch (Exception e) {
            log.error("Error creating authentication: {}", e.getMessage(), e);
            return ApiResponse.<CustomerAuthenticationDTO>error("Error creating authentication: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerAuthenticationDTO> authenticate(String username, String password, 
            String deviceId, String deviceType, String userAgent, String ipAddress) {
        try {
            Optional<CustomerAuthentication> authOpt = authenticationRepository.findByUsername(username);
            if (authOpt.isEmpty()) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Invalid credentials");
            }
            
            CustomerAuthentication authentication = authOpt.get();
            
            // Check if account is locked
            if (authentication.getStatus() == CustomerAuthentication.AuthStatus.LOCKED) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Account is locked");
            }
            
            // Check password
            if (!passwordEncoder.matches(password, authentication.getPasswordHash())) {
                // Increment failed login attempts
                authentication.setFailedLoginAttempts(authentication.getFailedLoginAttempts() + 1);
                if (authentication.getFailedLoginAttempts() >= 5) {
                    authentication.setStatus(CustomerAuthentication.AuthStatus.LOCKED);
                    authentication.setLockedUntil(LocalDateTime.now().plusHours(1));
                    
                    // Record lock event
                    lifecycleService.recordEvent(
                        authentication.getCustomer() != null ? authentication.getCustomer().getId() : null,
                        authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId() : null,
                        CustomerLifecycleEvent.EventType.ACCOUNT_LOCKED,
                        "Account locked due to too many failed login attempts",
                        "ACTIVE",
                        "LOCKED",
                        "SYSTEM",
                        "Failed login attempts",
                        false,
                        false
                    );
                }
                authenticationRepository.save(authentication);
                return ApiResponse.<CustomerAuthenticationDTO>error("Invalid credentials");
            }
            
            // Reset failed attempts
            authentication.setFailedLoginAttempts(0);
            authentication.setLastLoginAt(LocalDateTime.now());
            authentication.setLastLoginIp(ipAddress);
            authenticationRepository.save(authentication);
            
            // Create session
            CustomerSession session = new CustomerSession();
            if (authentication.getCustomer() != null) {
                session.setCustomer(authentication.getCustomer());
            }
            if (authentication.getCorporateCustomer() != null) {
                session.setCorporateCustomer(authentication.getCorporateCustomer());
            }
            session.setSessionToken(UUID.randomUUID().toString());
            session.setDeviceId(deviceId);
            session.setDeviceType(deviceType);
            session.setUserAgent(userAgent);
            session.setIpAddress(ipAddress);
            session.setCreatedAt(LocalDateTime.now());
            session.setLastAccessedAt(LocalDateTime.now());
            session.setExpiresAt(LocalDateTime.now().plusMinutes(authentication.getSessionTimeoutMinutes()));
            sessionRepository.save(session);
            
            // Record successful login event
            lifecycleService.recordEvent(
                authentication.getCustomer() != null ? authentication.getCustomer().getId() : null,
                authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId() : null,
                CustomerLifecycleEvent.EventType.LOGIN_SUCCESSFUL,
                "User logged in successfully",
                null,
                "ACTIVE",
                username,
                "User login",
                false,
                false
            );
            
            CustomerAuthenticationDTO dto = mapToDTO(authentication);
            return ApiResponse.success(dto, "Authentication successful");
            
        } catch (Exception e) {
            log.error("Error during authentication: {}", e.getMessage(), e);
            return ApiResponse.<CustomerAuthenticationDTO>error("Error during authentication: " + e.getMessage());
        }
    }

    public ApiResponse<Void> logout(String sessionToken) {
        try {
            Optional<CustomerSession> sessionOpt = sessionRepository.findBySessionToken(sessionToken);
            if (sessionOpt.isPresent()) {
                CustomerSession session = sessionOpt.get();
                sessionRepository.delete(session);
                
                log.info("User logged out successfully, session token: {}", sessionToken);
                return ApiResponse.success(null, "Logged out successfully");
            } else {
                return ApiResponse.<Void>error("Invalid session token");
            }
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage(), e);
            return ApiResponse.<Void>error("Error during logout: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerAuthenticationDTO> enableTwoFactor(UUID authenticationId, String twoFactorSecret) {
        try {
            Optional<CustomerAuthentication> authOpt = authenticationRepository.findById(authenticationId);
            if (authOpt.isEmpty()) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Authentication not found");
            }
            
            CustomerAuthentication authentication = authOpt.get();
            authentication.setTwoFactorEnabled(true);
            authentication.setTwoFactorSecret(twoFactorSecret);
            authenticationRepository.save(authentication);
            
            // Record event
            lifecycleService.recordEvent(
                authentication.getCustomer() != null ? authentication.getCustomer().getId() : null,
                authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId() : null,
                CustomerLifecycleEvent.EventType.TWO_FACTOR_ENABLED,
                "Two-factor authentication enabled",
                null,
                null,
                authentication.getUsername(),
                "2FA enable",
                false,
                false
            );
            
            CustomerAuthenticationDTO dto = mapToDTO(authentication);
            return ApiResponse.success(dto, "Two-factor authentication enabled");
            
        } catch (Exception e) {
            log.error("Error enabling two-factor authentication: {}", e.getMessage(), e);
            return ApiResponse.<CustomerAuthenticationDTO>error("Error enabling two-factor authentication: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerAuthenticationDTO> disableTwoFactor(UUID authenticationId) {
        try {
            Optional<CustomerAuthentication> authOpt = authenticationRepository.findById(authenticationId);
            if (authOpt.isEmpty()) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Authentication not found");
            }
            
            CustomerAuthentication authentication = authOpt.get();
            authentication.setTwoFactorEnabled(false);
            authentication.setTwoFactorSecret(null);
            authenticationRepository.save(authentication);
            
            // Record event
            lifecycleService.recordEvent(
                authentication.getCustomer() != null ? authentication.getCustomer().getId() : null,
                authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId() : null,
                CustomerLifecycleEvent.EventType.TWO_FACTOR_DISABLED,
                "Two-factor authentication disabled",
                null,
                null,
                authentication.getUsername(),
                "2FA disable",
                false,
                false
            );
            
            CustomerAuthenticationDTO dto = mapToDTO(authentication);
            return ApiResponse.success(dto, "Two-factor authentication disabled");
            
        } catch (Exception e) {
            log.error("Error disabling two-factor authentication: {}", e.getMessage(), e);
            return ApiResponse.<CustomerAuthenticationDTO>error("Error disabling two-factor authentication: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerAuthenticationDTO> changePassword(UUID authenticationId, String currentPassword, String newPassword) {
        try {
            Optional<CustomerAuthentication> authOpt = authenticationRepository.findById(authenticationId);
            if (authOpt.isEmpty()) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Authentication not found");
            }
            
            CustomerAuthentication authentication = authOpt.get();
            
            // Check current password
            if (!passwordEncoder.matches(currentPassword, authentication.getPasswordHash())) {
                return ApiResponse.<CustomerAuthenticationDTO>error("Current password is incorrect");
            }
            
            // Update password
            authentication.setPasswordHash(passwordEncoder.encode(newPassword));
            authentication.setSalt(UUID.randomUUID().toString());
            authentication.setPasswordChangedAt(LocalDateTime.now());
            authentication.setPasswordExpiresAt(LocalDateTime.now().plusDays(90));
            authenticationRepository.save(authentication);
            
            // Record event
            lifecycleService.recordEvent(
                authentication.getCustomer() != null ? authentication.getCustomer().getId() : null,
                authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId() : null,
                CustomerLifecycleEvent.EventType.PASSWORD_CHANGED,
                "Password changed successfully",
                null,
                null,
                authentication.getUsername(),
                "Password change",
                false,
                false
            );
            
            CustomerAuthenticationDTO dto = mapToDTO(authentication);
            return ApiResponse.success(dto, "Password changed successfully");
            
        } catch (Exception e) {
            log.error("Error changing password: {}", e.getMessage(), e);
            return ApiResponse.<CustomerAuthenticationDTO>error("Error changing password: " + e.getMessage());
        }
    }

    public ApiResponse<List<CustomerSession>> getActiveSessions(UUID customerId, UUID corporateCustomerId) {
        try {
            List<CustomerSession> sessions;
            if (customerId != null) {
                sessions = sessionRepository.findActiveByCustomerId(customerId);
            } else if (corporateCustomerId != null) {
                sessions = sessionRepository.findActiveByCorporateCustomerId(corporateCustomerId);
            } else {
                return ApiResponse.<List<CustomerSession>>error("Customer ID or Corporate Customer ID must be provided");
            }
            
            return ApiResponse.success(sessions, "Active sessions retrieved successfully");
            
        } catch (Exception e) {
            log.error("Error retrieving active sessions: {}", e.getMessage(), e);
            return ApiResponse.<List<CustomerSession>>error("Error retrieving active sessions: " + e.getMessage());
        }
    }

    public ApiResponse<Void> revokeAllSessions(UUID customerId, UUID corporateCustomerId) {
        try {
            if (customerId != null) {
                List<CustomerSession> sessions = sessionRepository.findActiveByCustomerId(customerId);
                sessionRepository.deleteAll(sessions);
            } else if (corporateCustomerId != null) {
                List<CustomerSession> sessions = sessionRepository.findActiveByCorporateCustomerId(corporateCustomerId);
                sessionRepository.deleteAll(sessions);
            } else {
                return ApiResponse.<Void>error("Customer ID or Corporate Customer ID must be provided");
            }
            
            return ApiResponse.success(null, "All sessions revoked successfully");
            
        } catch (Exception e) {
            log.error("Error revoking sessions: {}", e.getMessage(), e);
            return ApiResponse.<Void>error("Error revoking sessions: " + e.getMessage());
        }
    }

    private CustomerAuthenticationDTO mapToDTO(CustomerAuthentication authentication) {
        return CustomerAuthenticationDTO.builder()
            .id(authentication.getId().toString())
            .customerId(authentication.getCustomer() != null ? authentication.getCustomer().getId().toString() : null)
            .corporateCustomerId(authentication.getCorporateCustomer() != null ? authentication.getCorporateCustomer().getId().toString() : null)
            .username(authentication.getUsername())
            .status(authentication.getStatus().name())
            .lastLoginAt(authentication.getLastLoginAt())
            .lastLoginIp(authentication.getLastLoginIp())
            .failedLoginAttempts(authentication.getFailedLoginAttempts())
            .lockedUntil(authentication.getLockedUntil())
            .passwordChangedAt(authentication.getPasswordChangedAt())
            .passwordExpiresAt(authentication.getPasswordExpiresAt())
            .twoFactorEnabled(authentication.getTwoFactorEnabled())
            .twoFactorSecret(authentication.getTwoFactorSecret())
            .biometricEnabled(authentication.getBiometricEnabled())
            .sessionTimeoutMinutes(authentication.getSessionTimeoutMinutes())
            .maxConcurrentSessions(authentication.getMaxConcurrentSessions())
            .createdAt(authentication.getCreatedAt())
            .updatedAt(authentication.getUpdatedAt())
            .build();
    }
}