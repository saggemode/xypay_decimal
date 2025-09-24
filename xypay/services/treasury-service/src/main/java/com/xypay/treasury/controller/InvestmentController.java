package com.xypay.treasury.controller;

import com.xypay.treasury.dto.InvestmentRequest;
import com.xypay.treasury.domain.Investment;
import com.xypay.treasury.service.InvestmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury/investment")
@CrossOrigin(origins = "*")
public class InvestmentController {

    @Autowired
    private InvestmentService investmentService;

    @PostMapping("/create")
    public ResponseEntity<?> createInvestment(@RequestBody InvestmentRequest request) {
        try {
            var result = investmentService.createInvestment(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Investment created successfully",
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
    public ResponseEntity<?> getInvestmentsByCurrencyAndStatus(
            @PathVariable String currency,
            @PathVariable String status) {
        try {
            List<Investment> investments = investmentService.getInvestmentsByCurrencyAndStatus(currency, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "investments", investments,
                "count", investments.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/type/{investmentType}/status/{status}")
    public ResponseEntity<?> getInvestmentsByTypeAndStatus(
            @PathVariable String investmentType,
            @PathVariable String status) {
        try {
            List<Investment> investments = investmentService.getInvestmentsByTypeAndStatus(investmentType, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "investments", investments,
                "count", investments.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/maturing")
    public ResponseEntity<?> getInvestmentsMaturingBetween(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            List<Investment> investments = investmentService.getInvestmentsMaturingBetween(startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "investments", investments,
                "count", investments.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getInvestmentSummary(@RequestParam String currency) {
        try {
            Map<String, Object> summary = investmentService.getInvestmentSummary(currency);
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

    @PutMapping("/{investmentId}/value")
    public ResponseEntity<?> updateInvestmentValue(
            @PathVariable UUID investmentId,
            @RequestParam BigDecimal newValue,
            @RequestParam String updatedBy) {
        try {
            Map<String, Object> result = investmentService.updateInvestmentValue(investmentId, newValue, updatedBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Investment value updated successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/returns")
    public ResponseEntity<?> calculateInvestmentReturns(
            @RequestParam String currency,
            @RequestParam LocalDate fromDate,
            @RequestParam LocalDate toDate) {
        try {
            Map<String, Object> returns = investmentService.calculateInvestmentReturns(currency, fromDate, toDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "returns", returns
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/risk-analysis")
    public ResponseEntity<?> getRiskAnalysis(@RequestParam String currency) {
        try {
            Map<String, Object> analysis = investmentService.getRiskAnalysis(currency);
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
        return ResponseEntity.ok(Map.of("status", "Investment Service is healthy"));
    }
}
