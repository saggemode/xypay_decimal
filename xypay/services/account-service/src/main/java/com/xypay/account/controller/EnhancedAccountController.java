package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AccountDTO;
import com.xypay.common.entity.Account;
import com.xypay.account.service.EnhancedAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class EnhancedAccountController {

    private final EnhancedAccountService enhancedAccountService;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountDTO>> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        log.info("Creating new account for customer: {}", accountDTO.getCustomerId());
        ApiResponse<AccountDTO> response = enhancedAccountService.createAccount(accountDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountById(@PathVariable UUID accountId) {
        log.info("Retrieving account with ID: {}", accountId);
        ApiResponse<AccountDTO> response = enhancedAccountService.getAccountById(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountByAccountNumber(@PathVariable String accountNumber) {
        log.info("Retrieving account with number: {}", accountNumber);
        ApiResponse<AccountDTO> response = enhancedAccountService.getAccountByAccountNumber(accountNumber);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<ApiResponse<AccountDTO>> updateAccount(@PathVariable UUID accountId, 
                                                               @Valid @RequestBody AccountDTO accountDTO) {
        log.info("Updating account with ID: {}", accountId);
        ApiResponse<AccountDTO> response = enhancedAccountService.updateAccount(accountId, accountDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{accountId}/close")
    public ResponseEntity<ApiResponse<Void>> closeAccount(@PathVariable UUID accountId, 
                                                        @RequestParam String reason) {
        log.info("Closing account with ID: {}", accountId);
        ApiResponse<Void> response = enhancedAccountService.closeAccount(accountId, reason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{accountId}/freeze")
    public ResponseEntity<ApiResponse<AccountDTO>> freezeAccount(@PathVariable UUID accountId, 
                                                               @RequestParam String reason) {
        log.info("Freezing account with ID: {}", accountId);
        ApiResponse<AccountDTO> response = enhancedAccountService.freezeAccount(accountId, reason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{accountId}/unfreeze")
    public ResponseEntity<ApiResponse<AccountDTO>> unfreezeAccount(@PathVariable UUID accountId, 
                                                                 @RequestParam String reason) {
        log.info("Unfreezing account with ID: {}", accountId);
        ApiResponse<AccountDTO> response = enhancedAccountService.unfreezeAccount(accountId, reason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AccountDTO>>> getAllAccounts(Pageable pageable) {
        log.info("Retrieving all accounts with pagination");
        ApiResponse<Page<AccountDTO>> response = enhancedAccountService.getAllAccounts(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getAccountsByCustomerId(@PathVariable UUID customerId) {
        log.info("Retrieving accounts for customer: {}", customerId);
        ApiResponse<List<AccountDTO>> response = enhancedAccountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{accountType}")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getAccountsByType(@PathVariable Account.AccountType accountType) {
        log.info("Retrieving accounts by type: {}", accountType);
        ApiResponse<List<AccountDTO>> response = enhancedAccountService.getAccountsByType(accountType);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getAccountsByStatus(@PathVariable Account.AccountStatus status) {
        log.info("Retrieving accounts by status: {}", status);
        ApiResponse<List<AccountDTO>> response = enhancedAccountService.getAccountsByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Enhanced Account Service is healthy");
    }
}
