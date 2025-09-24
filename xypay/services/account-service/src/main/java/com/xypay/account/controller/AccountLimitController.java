package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AccountLimitDTO;
import com.xypay.common.entity.AccountLimit;
import com.xypay.account.service.AccountLimitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account-limits")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AccountLimitController {

    private final AccountLimitService accountLimitService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<List<AccountLimitDTO>>> getAccountLimits(@PathVariable UUID accountId) {
        log.info("Retrieving limits for account: {}", accountId);
        ApiResponse<List<AccountLimitDTO>> response = accountLimitService.getAccountLimits(accountId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<AccountLimitDTO>> createAccountLimit(@PathVariable UUID accountId, 
                                                                         @Valid @RequestBody AccountLimitDTO limitDTO) {
        log.info("Creating limit for account: {}", accountId);
        ApiResponse<AccountLimitDTO> response = accountLimitService.createAccountLimit(accountId, limitDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{limitId}")
    public ResponseEntity<ApiResponse<AccountLimitDTO>> updateAccountLimit(@PathVariable UUID limitId, 
                                                                         @Valid @RequestBody AccountLimitDTO limitDTO) {
        log.info("Updating limit with ID: {}", limitId);
        ApiResponse<AccountLimitDTO> response = accountLimitService.updateAccountLimit(limitId, limitDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @DeleteMapping("/{limitId}")
    public ResponseEntity<ApiResponse<Boolean>> deleteAccountLimit(@PathVariable UUID limitId) {
        log.info("Deleting limit with ID: {}", limitId);
        ApiResponse<Boolean> response = accountLimitService.deleteAccountLimit(limitId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/account/{accountId}/check")
    public ResponseEntity<ApiResponse<Boolean>> checkLimit(@PathVariable UUID accountId, 
                                                         @RequestParam AccountLimit.LimitType limitType, 
                                                         @RequestParam BigDecimal amount) {
        log.info("Checking limit for account: {} type: {} amount: {}", accountId, limitType, amount);
        ApiResponse<Boolean> response = accountLimitService.checkLimitExceeded(accountId, limitType, amount);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/account/{accountId}/reset")
    public ResponseEntity<ApiResponse<Boolean>> resetAccountLimits(@PathVariable UUID accountId, 
                                                              @RequestParam String resetType) {
        log.info("Resetting limits for account: {} type: {}", accountId, resetType);
        ApiResponse<Boolean> response = accountLimitService.resetAccountLimits(accountId, resetType);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/exceeded")
    public ResponseEntity<ApiResponse<List<AccountLimitDTO>>> getExceededLimits() {
        log.info("Retrieving exceeded limits");
        ApiResponse<List<AccountLimitDTO>> response = accountLimitService.getExceededLimits();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring")
    public ResponseEntity<ApiResponse<List<AccountLimitDTO>>> getExpiringLimits() {
        log.info("Retrieving expiring limits");
        ApiResponse<List<AccountLimitDTO>> response = accountLimitService.getExpiringLimits();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Account Limit Service is healthy");
    }
}
