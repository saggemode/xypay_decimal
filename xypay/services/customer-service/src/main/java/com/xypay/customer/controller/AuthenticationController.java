package com.xypay.customer.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.CustomerAuthenticationDTO;
import com.xypay.common.entity.CustomerSession;
import com.xypay.customer.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CustomerAuthenticationDTO>> createAuthentication(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) UUID corporateCustomerId,
            @RequestParam String username,
            @RequestParam String password) {
        
        log.info("Creating authentication for username: {}", username);
        ApiResponse<CustomerAuthenticationDTO> response = authenticationService.createAuthentication(customerId, corporateCustomerId, username, password);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<CustomerAuthenticationDTO>> authenticate(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String userAgent,
            @RequestParam(required = false) String ipAddress) {
        
        log.info("Authenticating user: {}", username);
        ApiResponse<CustomerAuthenticationDTO> response = authenticationService.authenticate(username, password, deviceId, deviceType, userAgent, ipAddress);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.UNAUTHORIZED)
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestParam String sessionToken) {
        log.info("Logging out session: {}", sessionToken);
        ApiResponse<Void> response = authenticationService.logout(sessionToken);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{authenticationId}/two-factor/enable")
    public ResponseEntity<ApiResponse<CustomerAuthenticationDTO>> enableTwoFactor(
            @PathVariable UUID authenticationId,
            @RequestParam String twoFactorSecret) {
        
        log.info("Enabling two-factor authentication for: {}", authenticationId);
        ApiResponse<CustomerAuthenticationDTO> response = authenticationService.enableTwoFactor(authenticationId, twoFactorSecret);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{authenticationId}/two-factor/disable")
    public ResponseEntity<ApiResponse<CustomerAuthenticationDTO>> disableTwoFactor(@PathVariable UUID authenticationId) {
        log.info("Disabling two-factor authentication for: {}", authenticationId);
        ApiResponse<CustomerAuthenticationDTO> response = authenticationService.disableTwoFactor(authenticationId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{authenticationId}/password/change")
    public ResponseEntity<ApiResponse<CustomerAuthenticationDTO>> changePassword(
            @PathVariable UUID authenticationId,
            @RequestParam String currentPassword,
            @RequestParam String newPassword) {
        
        log.info("Changing password for authentication: {}", authenticationId);
        ApiResponse<CustomerAuthenticationDTO> response = authenticationService.changePassword(authenticationId, currentPassword, newPassword);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/sessions/active")
    public ResponseEntity<ApiResponse<List<CustomerSession>>> getActiveSessions(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) UUID corporateCustomerId) {
        
        log.info("Retrieving active sessions for customer: {}", customerId);
        ApiResponse<List<CustomerSession>> response = authenticationService.getActiveSessions(customerId, corporateCustomerId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sessions/revoke-all")
    public ResponseEntity<ApiResponse<Void>> revokeAllSessions(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) UUID corporateCustomerId) {
        
        log.info("Revoking all sessions for customer: {}", customerId);
        ApiResponse<Void> response = authenticationService.revokeAllSessions(customerId, corporateCustomerId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Authentication Service is healthy");
    }
}
