package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AccountHoldDTO;
import com.xypay.common.entity.AccountHold;
import com.xypay.account.service.AccountHoldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account-holds")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AccountHoldController {

    private final AccountHoldService accountHoldService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getAccountHolds(@PathVariable UUID accountId) {
        log.info("Retrieving holds for account: {}", accountId);
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getAccountHolds(accountId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/{accountId}/active")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getActiveAccountHolds(@PathVariable UUID accountId) {
        log.info("Retrieving active holds for account: {}", accountId);
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getActiveAccountHolds(accountId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<AccountHoldDTO>> placeHold(@PathVariable UUID accountId, 
                                                               @Valid @RequestBody AccountHoldDTO holdDTO) {
        log.info("Placing hold on account: {}", accountId);
        ApiResponse<AccountHoldDTO> response = accountHoldService.placeHold(accountId, holdDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{holdId}/release")
    public ResponseEntity<ApiResponse<AccountHoldDTO>> releaseHold(@PathVariable UUID holdId, 
                                                                 @RequestParam String releasedBy, 
                                                                 @RequestParam String releasedReason) {
        log.info("Releasing hold with ID: {}", holdId);
        ApiResponse<AccountHoldDTO> response = accountHoldService.releaseHold(holdId, releasedBy, releasedReason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/{holdId}/partial-release")
    public ResponseEntity<ApiResponse<AccountHoldDTO>> partialReleaseHold(@PathVariable UUID holdId, 
                                                                        @RequestParam BigDecimal amount, 
                                                                        @RequestParam String releasedBy, 
                                                                        @RequestParam String releasedReason) {
        log.info("Partially releasing hold with ID: {} amount: {}", holdId, amount);
        ApiResponse<AccountHoldDTO> response = accountHoldService.partialReleaseHold(holdId, amount, releasedBy, releasedReason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{holdId}")
    public ResponseEntity<ApiResponse<AccountHoldDTO>> getHoldById(@PathVariable UUID holdId) {
        log.info("Retrieving hold with ID: {}", holdId);
        ApiResponse<AccountHoldDTO> response = accountHoldService.getHoldById(holdId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/reference/{holdReference}")
    public ResponseEntity<ApiResponse<AccountHoldDTO>> getHoldByReference(@PathVariable String holdReference) {
        log.info("Retrieving hold with reference: {}", holdReference);
        ApiResponse<AccountHoldDTO> response = accountHoldService.getHoldByReference(holdReference);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/expired")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getExpiredHolds() {
        log.info("Retrieving expired holds");
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getExpiredHolds();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/expiring")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getExpiringHolds() {
        log.info("Retrieving expiring holds");
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getExpiringHolds();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type/{holdType}")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getHoldsByType(@PathVariable AccountHold.HoldType holdType) {
        log.info("Retrieving holds by type: {}", holdType);
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getHoldsByType(holdType);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transaction/{transactionReference}")
    public ResponseEntity<ApiResponse<List<AccountHoldDTO>>> getHoldsByTransaction(@PathVariable String transactionReference) {
        log.info("Retrieving holds by transaction: {}", transactionReference);
        ApiResponse<List<AccountHoldDTO>> response = accountHoldService.getHoldsByTransaction(transactionReference);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Account Hold Service is healthy");
    }
}
