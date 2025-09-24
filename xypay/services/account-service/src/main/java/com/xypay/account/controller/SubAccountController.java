package com.xypay.account.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.SubAccountDTO;
import com.xypay.account.service.SubAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sub-accounts")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class SubAccountController {

    private final SubAccountService subAccountService;

    @PostMapping
    public ResponseEntity<ApiResponse<SubAccountDTO>> createSubAccount(@Valid @RequestBody SubAccountDTO subAccountDTO) {
        log.info("Creating new sub-account: {}", subAccountDTO.getSubAccountName());
        ApiResponse<SubAccountDTO> response = subAccountService.createSubAccount(subAccountDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{subAccountId}")
    public ResponseEntity<ApiResponse<SubAccountDTO>> getSubAccountById(@PathVariable UUID subAccountId) {
        log.info("Retrieving sub-account with ID: {}", subAccountId);
        ApiResponse<SubAccountDTO> response = subAccountService.getSubAccountById(subAccountId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/parent/{parentAccountId}")
    public ResponseEntity<ApiResponse<List<SubAccountDTO>>> getSubAccountsByParentAccount(@PathVariable UUID parentAccountId) {
        log.info("Retrieving sub-accounts for parent account: {}", parentAccountId);
        ApiResponse<List<SubAccountDTO>> response = subAccountService.getSubAccountsByParentAccount(parentAccountId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<SubAccountDTO>>> getSubAccountsByCustomer(@PathVariable String customerId) {
        log.info("Retrieving sub-accounts for customer: {}", customerId);
        ApiResponse<List<SubAccountDTO>> response = subAccountService.getSubAccountsByCustomer(customerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{subAccountId}/close")
    public ResponseEntity<ApiResponse<SubAccountDTO>> closeSubAccount(@PathVariable UUID subAccountId, 
                                                                    @RequestParam String reason) {
        log.info("Closing sub-account with ID: {}", subAccountId);
        ApiResponse<SubAccountDTO> response = subAccountService.closeSubAccount(subAccountId, reason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Sub-Account Service is healthy");
    }
}
