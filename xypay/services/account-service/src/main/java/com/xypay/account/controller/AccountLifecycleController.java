package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AccountLifecycleEventDTO;
import com.xypay.common.entity.AccountLifecycleEvent;
import com.xypay.account.service.AccountLifecycleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/account-lifecycle")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AccountLifecycleController {

    private final AccountLifecycleService lifecycleService;

    @GetMapping("/accounts/{accountId}/events")
    public ResponseEntity<List<AccountLifecycleEvent>> getAccountLifecycleEvents(@PathVariable UUID accountId) {
        log.info("Retrieving lifecycle events for account: {}", accountId);
        List<AccountLifecycleEvent> events = lifecycleService.getAccountLifecycleEvents(accountId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/sub-accounts/{subAccountId}/events")
    public ResponseEntity<List<AccountLifecycleEvent>> getSubAccountLifecycleEvents(@PathVariable UUID subAccountId) {
        log.info("Retrieving lifecycle events for sub-account: {}", subAccountId);
        List<AccountLifecycleEvent> events = lifecycleService.getSubAccountLifecycleEvents(subAccountId);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/events/type/{eventType}")
    public ResponseEntity<ApiResponse<Page<AccountLifecycleEventDTO>>> getEventsByType(@PathVariable AccountLifecycleEvent.EventType eventType, 
                                                                                     Pageable pageable) {
        log.info("Retrieving events by type: {}", eventType);
        ApiResponse<Page<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByType(eventType, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/date-range")
    public ResponseEntity<ApiResponse<Page<AccountLifecycleEventDTO>>> getEventsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Pageable pageable) {
        log.info("Retrieving events by date range: {} to {}", startDate, endDate);
        ApiResponse<Page<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/triggered-by/{triggeredBy}")
    public ResponseEntity<ApiResponse<Page<AccountLifecycleEventDTO>>> getEventsByTriggeredBy(@PathVariable String triggeredBy, 
                                                                                             Pageable pageable) {
        log.info("Retrieving events triggered by: {}", triggeredBy);
        ApiResponse<Page<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByTriggeredBy(triggeredBy, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/automated/{isAutomated}")
    public ResponseEntity<ApiResponse<Page<AccountLifecycleEventDTO>>> getEventsByAutomationStatus(@PathVariable Boolean isAutomated, 
                                                                                                  Pageable pageable) {
        log.info("Retrieving events by automation status: {}", isAutomated);
        ApiResponse<Page<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByAutomationStatus(isAutomated, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/approval-required/{requiresApproval}")
    public ResponseEntity<ApiResponse<Page<AccountLifecycleEventDTO>>> getEventsByApprovalRequired(@PathVariable Boolean requiresApproval, 
                                                                                                  Pageable pageable) {
        log.info("Retrieving events by approval required: {}", requiresApproval);
        ApiResponse<Page<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByApprovalRequired(requiresApproval, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/channel/{channel}")
    public ResponseEntity<ApiResponse<List<AccountLifecycleEventDTO>>> getEventsByChannel(@PathVariable String channel) {
        log.info("Retrieving events by channel: {}", channel);
        ApiResponse<List<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByChannel(channel);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/branch/{branchCode}")
    public ResponseEntity<ApiResponse<List<AccountLifecycleEventDTO>>> getEventsByBranch(@PathVariable String branchCode) {
        log.info("Retrieving events by branch: {}", branchCode);
        ApiResponse<List<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByBranch(branchCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<List<AccountLifecycleEventDTO>>> getEventsByTransaction(@PathVariable String transactionId) {
        log.info("Retrieving events by transaction: {}", transactionId);
        ApiResponse<List<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByTransaction(transactionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/events/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AccountLifecycleEventDTO>>> getEventsByCustomer(@PathVariable String customerId) {
        log.info("Retrieving events by customer: {}", customerId);
        ApiResponse<List<AccountLifecycleEventDTO>> response = lifecycleService.getEventsByCustomer(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/events-by-type")
    public ResponseEntity<ApiResponse<List<Object>>> getEventsByTypeAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Retrieving events analytics by type from {} to {}", startDate, endDate);
        ApiResponse<List<Object>> response = lifecycleService.getEventsByTypeAnalytics(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/events-by-triggered-by")
    public ResponseEntity<ApiResponse<List<Object>>> getEventsByTriggeredByAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Retrieving events analytics by triggered by from {} to {}", startDate, endDate);
        ApiResponse<List<Object>> response = lifecycleService.getEventsByTriggeredByAnalytics(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/events-by-channel")
    public ResponseEntity<ApiResponse<List<Object>>> getEventsByChannelAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Retrieving events analytics by channel from {} to {}", startDate, endDate);
        ApiResponse<List<Object>> response = lifecycleService.getEventsByChannelAnalytics(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/analytics/events-by-branch")
    public ResponseEntity<ApiResponse<List<Object>>> getEventsByBranchAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("Retrieving events analytics by branch from {} to {}", startDate, endDate);
        ApiResponse<List<Object>> response = lifecycleService.getEventsByBranchAnalytics(startDate, endDate);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Account Lifecycle Service is healthy");
    }
}
