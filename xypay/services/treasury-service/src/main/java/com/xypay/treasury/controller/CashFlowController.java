package com.xypay.treasury.controller;

import com.xypay.treasury.dto.CashFlowRequest;
import com.xypay.treasury.domain.CashFlow;
import com.xypay.treasury.service.CashFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury/cash-flow")
@CrossOrigin(origins = "*")
public class CashFlowController {

    @Autowired
    private CashFlowService cashFlowService;

    @PostMapping("/create")
    public ResponseEntity<?> createCashFlow(@RequestBody CashFlowRequest request) {
        try {
            var result = cashFlowService.createCashFlow(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cash flow created successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/currency/{currency}/date-range")
    public ResponseEntity<?> getCashFlowsByDateRange(
            @PathVariable String currency,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            List<CashFlow> cashFlows = cashFlowService.getCashFlowsByCurrencyAndDateRange(currency, startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "cashFlows", cashFlows,
                "count", cashFlows.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/currency/{currency}/status/{status}")
    public ResponseEntity<?> getCashFlowsByStatus(
            @PathVariable String currency,
            @PathVariable String status) {
        try {
            List<CashFlow> cashFlows = cashFlowService.getCashFlowsByStatus(currency, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "cashFlows", cashFlows,
                "count", cashFlows.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getCashFlowSummary(
            @RequestParam String currency,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            Map<String, Object> summary = cashFlowService.getCashFlowSummary(currency, startDate, endDate);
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

    @GetMapping("/projection")
    public ResponseEntity<?> getCashFlowProjection(
            @RequestParam String currency,
            @RequestParam LocalDate fromDate,
            @RequestParam int days) {
        try {
            Map<String, Object> projection = cashFlowService.getCashFlowProjection(currency, fromDate, days);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "projection", projection
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PutMapping("/{cashFlowId}/status")
    public ResponseEntity<?> updateCashFlowStatus(
            @PathVariable UUID cashFlowId,
            @RequestParam String status,
            @RequestParam String updatedBy) {
        try {
            Map<String, Object> result = cashFlowService.updateCashFlowStatus(cashFlowId, status, updatedBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cash flow status updated successfully",
                "data", result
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
        return ResponseEntity.ok(Map.of("status", "Cash Flow Service is healthy"));
    }
}
