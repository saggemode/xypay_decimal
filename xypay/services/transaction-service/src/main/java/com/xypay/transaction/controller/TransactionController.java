package com.xypay.transaction.controller;

import com.xypay.transaction.dto.*;
import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import com.xypay.transaction.domain.StandingInstruction;
import com.xypay.transaction.domain.ReconciliationRecord;
import com.xypay.transaction.service.TransactionService;
import com.xypay.transaction.service.StandingInstructionService;
import com.xypay.transaction.service.ReconciliationService;
import com.xypay.transaction.service.ExternalTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private StandingInstructionService standingInstructionService;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private ExternalTransferService externalTransferService;

    // Basic transaction endpoints
    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransferRequest request) {
        try {
            var result = transactionService.processTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "Transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@Valid @RequestBody TransactionCreateRequest request) {
        try {
            var result = transactionService.processDeposit(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "Deposit processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<?> withdrawal(@Valid @RequestBody TransactionCreateRequest request) {
        try {
            var result = transactionService.processWithdrawal(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "Withdrawal processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Internal transfer endpoints
    @PostMapping("/internal-transfer")
    public ResponseEntity<?> internalTransfer(@Valid @RequestBody InternalTransferRequest request) {
        try {
            var result = transactionService.processInternalTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "Internal transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // External transfer endpoints
    @PostMapping("/external-transfer")
    public ResponseEntity<?> externalTransfer(@Valid @RequestBody ExternalTransferRequest request) {
        try {
            var result = transactionService.processExternalTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "External transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/swift-transfer")
    public ResponseEntity<?> swiftTransfer(@Valid @RequestBody ExternalTransferRequest request) {
        try {
            var result = externalTransferService.processSwiftTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "swiftMessageId", result.get("swiftMessageId"),
                "message", "SWIFT transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/iso20022-transfer")
    public ResponseEntity<?> iso20022Transfer(@Valid @RequestBody ExternalTransferRequest request) {
        try {
            var result = externalTransferService.processIso20022Transfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "isoMessageId", result.get("isoMessageId"),
                "message", "ISO 20022 transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/ach-transfer")
    public ResponseEntity<?> achTransfer(@Valid @RequestBody ExternalTransferRequest request) {
        try {
            var result = externalTransferService.processAchTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "ACH transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/wire-transfer")
    public ResponseEntity<?> wireTransfer(@Valid @RequestBody ExternalTransferRequest request) {
        try {
            var result = externalTransferService.processWireTransfer(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactionId", result.get("transactionId"),
                "message", "Wire transfer processed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Query endpoints
    @GetMapping("/{transactionId}")
    public ResponseEntity<?> getTransaction(@PathVariable UUID transactionId) {
        try {
            var transaction = transactionService.getTransaction(transactionId);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<?> getAccountTransactions(@PathVariable UUID accountId) {
        try {
            var transactions = transactionService.getAccountTransactions(accountId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/account/{accountId}/date-range")
    public ResponseEntity<?> getTransactionsByDateRange(
            @PathVariable UUID accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            var transactions = transactionService.getTransactionsByDateRange(accountId, startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/account/{accountId}/type/{transactionType}")
    public ResponseEntity<?> getTransactionsByType(
            @PathVariable UUID accountId,
            @PathVariable TransactionType transactionType) {
        try {
            var transactions = transactionService.getTransactionsByType(accountId, transactionType);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/account/{accountId}/status/{status}")
    public ResponseEntity<?> getTransactionsByStatus(
            @PathVariable UUID accountId,
            @PathVariable TransactionStatus status) {
        try {
            var transactions = transactionService.getTransactionsByStatus(accountId, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{transactionId}/reverse")
    public ResponseEntity<?> reverseTransaction(@PathVariable UUID transactionId) {
        try {
            var result = transactionService.reverseTransaction(transactionId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Transaction reversed successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Standing instruction endpoints
    @PostMapping("/standing-instructions")
    public ResponseEntity<?> createStandingInstruction(@Valid @RequestBody StandingInstructionRequest request) {
        try {
            var instruction = transactionService.createStandingInstruction(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "instructionId", instruction.getId(),
                "message", "Standing instruction created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/standing-instructions/account/{accountId}")
    public ResponseEntity<?> getAccountStandingInstructions(@PathVariable UUID accountId) {
        try {
            var instructions = standingInstructionService.getAccountStandingInstructions(accountId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "instructions", instructions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/standing-instructions/{instructionId}")
    public ResponseEntity<?> getStandingInstruction(@PathVariable UUID instructionId) {
        try {
            var instruction = standingInstructionService.getStandingInstruction(instructionId);
            return ResponseEntity.ok(instruction);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/standing-instructions/{instructionId}/cancel")
    public ResponseEntity<?> cancelStandingInstruction(
            @PathVariable UUID instructionId,
            @RequestParam String cancelledBy) {
        try {
            var instruction = standingInstructionService.cancelStandingInstruction(instructionId, cancelledBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Standing instruction cancelled successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // Reconciliation endpoints
    @PostMapping("/reconciliation")
    public ResponseEntity<?> createReconciliationRecord(@Valid @RequestBody ReconciliationRequest request) {
        try {
            var record = transactionService.createReconciliationRecord(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "recordId", record.getId(),
                "message", "Reconciliation record created successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/reconciliation/unreconciled")
    public ResponseEntity<?> getUnreconciledTransactions() {
        try {
            var transactions = transactionService.getUnreconciledTransactions();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/reconciliation/variances")
    public ResponseEntity<?> getVarianceRecords() {
        try {
            var records = transactionService.getVarianceRecords();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "records", records
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    // External transfer query endpoints
    @GetMapping("/external-transfers/system/{externalSystem}")
    public ResponseEntity<?> getExternalTransfersBySystem(@PathVariable String externalSystem) {
        try {
            var transactions = externalTransferService.getExternalTransfersBySystem(externalSystem);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/swift-transfers/{swiftMessageId}")
    public ResponseEntity<?> getSwiftTransfersByMessageId(@PathVariable String swiftMessageId) {
        try {
            var transactions = externalTransferService.getSwiftTransfersByMessageId(swiftMessageId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "transactions", transactions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "Transaction Service is healthy"));
    }
}
