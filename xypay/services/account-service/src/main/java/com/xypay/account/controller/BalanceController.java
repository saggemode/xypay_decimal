package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.account.service.BalanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/balances")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<ApiResponse<BigDecimal>> getAccountBalance(@PathVariable UUID accountId) {
        log.info("Retrieving balance for account: {}", accountId);
        ApiResponse<BigDecimal> response = balanceService.getAccountBalance(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/account/{accountId}/available")
    public ResponseEntity<ApiResponse<BigDecimal>> getAvailableBalance(@PathVariable UUID accountId) {
        log.info("Retrieving available balance for account: {}", accountId);
        ApiResponse<BigDecimal> response = balanceService.getAvailableBalance(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/account/{accountId}/holds")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalHolds(@PathVariable UUID accountId) {
        log.info("Retrieving total holds for account: {}", accountId);
        ApiResponse<BigDecimal> response = balanceService.getTotalHolds(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/account/{accountId}/available-for-withdrawal")
    public ResponseEntity<ApiResponse<BigDecimal>> getAvailableForWithdrawal(@PathVariable UUID accountId) {
        log.info("Retrieving available for withdrawal for account: {}", accountId);
        ApiResponse<BigDecimal> response = balanceService.getAvailableForWithdrawal(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @PutMapping("/account/{accountId}/credit")
    public ResponseEntity<ApiResponse<BigDecimal>> creditAccount(@PathVariable UUID accountId, 
                                                               @RequestParam BigDecimal amount, 
                                                               @RequestParam String reference, 
                                                               @RequestParam String description) {
        log.info("Crediting account: {} with amount: {}", accountId, amount);
        ApiResponse<BigDecimal> response = balanceService.creditAccount(accountId, amount, reference, description);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/account/{accountId}/debit")
    public ResponseEntity<ApiResponse<BigDecimal>> debitAccount(@PathVariable UUID accountId, 
                                                              @RequestParam BigDecimal amount, 
                                                              @RequestParam String reference, 
                                                              @RequestParam String description) {
        log.info("Debiting account: {} with amount: {}", accountId, amount);
        ApiResponse<BigDecimal> response = balanceService.debitAccount(accountId, amount, reference, description);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/account/{accountId}/hold")
    public ResponseEntity<ApiResponse<BigDecimal>> holdAmount(@PathVariable UUID accountId, 
                                                            @RequestParam BigDecimal amount, 
                                                            @RequestParam String reference, 
                                                            @RequestParam String reason) {
        log.info("Holding amount: {} on account: {}", amount, accountId);
        ApiResponse<BigDecimal> response = balanceService.holdAmount(accountId, amount, reference, reason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/account/{accountId}/release-hold")
    public ResponseEntity<ApiResponse<BigDecimal>> releaseHold(@PathVariable UUID accountId, 
                                                             @RequestParam String holdReference, 
                                                             @RequestParam String releasedBy) {
        log.info("Releasing hold: {} on account: {}", holdReference, accountId);
        ApiResponse<BigDecimal> response = balanceService.releaseHold(accountId, holdReference, releasedBy);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/account/{accountId}/history")
    public ResponseEntity<ApiResponse<Object>> getBalanceHistory(@PathVariable UUID accountId, 
                                                               @RequestParam(required = false) String startDate, 
                                                               @RequestParam(required = false) String endDate) {
        log.info("Retrieving balance history for account: {}", accountId);
        ApiResponse<Object> response = balanceService.getBalanceHistory(accountId, startDate, endDate);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/account/{accountId}/summary")
    public ResponseEntity<ApiResponse<Object>> getBalanceSummary(@PathVariable UUID accountId) {
        log.info("Retrieving balance summary for account: {}", accountId);
        ApiResponse<Object> response = balanceService.getBalanceSummary(accountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Balance Service is healthy");
    }
}