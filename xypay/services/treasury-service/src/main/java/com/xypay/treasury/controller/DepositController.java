package com.xypay.treasury.controller;

import com.xypay.treasury.dto.DepositRequest;
import com.xypay.treasury.domain.Deposit;
import com.xypay.treasury.service.DepositService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury/deposit")
@CrossOrigin(origins = "*")
public class DepositController {

    @Autowired
    private DepositService depositService;

    @PostMapping("/create")
    public ResponseEntity<?> createDeposit(@RequestBody DepositRequest request) {
        try {
            var result = depositService.createDeposit(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Deposit created successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/currency/{currency}/status/{status}")
    public ResponseEntity<?> getDepositsByCurrencyAndStatus(
            @PathVariable String currency,
            @PathVariable String status) {
        try {
            List<Deposit> deposits = depositService.getDepositsByCurrencyAndStatus(currency, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "deposits", deposits,
                "count", deposits.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/type/{depositType}/status/{status}")
    public ResponseEntity<?> getDepositsByTypeAndStatus(
            @PathVariable String depositType,
            @PathVariable String status) {
        try {
            List<Deposit> deposits = depositService.getDepositsByTypeAndStatus(depositType, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "deposits", deposits,
                "count", deposits.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/bank/{bankName}/status/{status}")
    public ResponseEntity<?> getDepositsByBank(
            @PathVariable String bankName,
            @PathVariable String status) {
        try {
            List<Deposit> deposits = depositService.getDepositsByBank(bankName, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "deposits", deposits,
                "count", deposits.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/maturing")
    public ResponseEntity<?> getDepositsMaturingBetween(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            List<Deposit> deposits = depositService.getDepositsMaturingBetween(startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "deposits", deposits,
                "count", deposits.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getDepositSummary(@RequestParam String currency) {
        try {
            Map<String, Object> summary = depositService.getDepositSummary(currency);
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

    @PutMapping("/{depositId}/balance")
    public ResponseEntity<?> updateDepositBalance(
            @PathVariable UUID depositId,
            @RequestParam BigDecimal newBalance,
            @RequestParam String updatedBy) {
        try {
            Map<String, Object> result = depositService.updateDepositBalance(depositId, newBalance, updatedBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Deposit balance updated successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/interest-accrual")
    public ResponseEntity<?> calculateInterestAccrual(
            @RequestParam String currency,
            @RequestParam LocalDate calculationDate) {
        try {
            Map<String, Object> accrual = depositService.calculateInterestAccrual(currency, calculationDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "accrual", accrual
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/bank-concentration")
    public ResponseEntity<?> getBankConcentrationAnalysis(@RequestParam String currency) {
        try {
            Map<String, Object> analysis = depositService.getBankConcentrationAnalysis(currency);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "analysis", analysis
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
        return ResponseEntity.ok(Map.of("status", "Deposit Service is healthy"));
    }
}
