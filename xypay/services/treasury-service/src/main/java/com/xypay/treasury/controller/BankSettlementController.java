package com.xypay.treasury.controller;

import com.xypay.treasury.dto.BankSettlementRequest;
import com.xypay.treasury.domain.BankSettlement;
import com.xypay.treasury.service.BankSettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury/bank-settlement")
@CrossOrigin(origins = "*")
public class BankSettlementController {

    @Autowired
    private BankSettlementService bankSettlementService;

    @PostMapping("/create")
    public ResponseEntity<?> createSettlement(@RequestBody BankSettlementRequest request) {
        try {
            var result = bankSettlementService.createSettlement(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Bank settlement created successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{settlementId}/process")
    public ResponseEntity<?> processSettlement(
            @PathVariable UUID settlementId,
            @RequestParam String processedBy) {
        try {
            Map<String, Object> result = bankSettlementService.processSettlement(settlementId, processedBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Settlement processed successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<?> getSettlementsByStatus(@PathVariable String status) {
        try {
            List<BankSettlement> settlements = bankSettlementService.getSettlementsByStatus(status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "settlements", settlements,
                "count", settlements.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/type/{settlementType}/status/{status}")
    public ResponseEntity<?> getSettlementsByTypeAndStatus(
            @PathVariable String settlementType,
            @PathVariable String status) {
        try {
            List<BankSettlement> settlements = bankSettlementService.getSettlementsByTypeAndStatus(settlementType, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "settlements", settlements,
                "count", settlements.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSettlementSummary(
            @RequestParam String currency,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            Map<String, Object> summary = bankSettlementService.getSettlementSummary(currency, startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "summary", summary
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingSettlements() {
        try {
            Map<String, Object> pendingSettlements = bankSettlementService.getPendingSettlements();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", pendingSettlements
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
        return ResponseEntity.ok(Map.of("status", "Bank Settlement Service is healthy"));
    }
}
