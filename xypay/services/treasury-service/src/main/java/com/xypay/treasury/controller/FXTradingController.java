package com.xypay.treasury.controller;

import com.xypay.treasury.dto.FXTradeRequest;
import com.xypay.treasury.domain.FXTrade;
import com.xypay.treasury.service.FXTradingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/treasury/fx-trading")
@CrossOrigin(origins = "*")
public class FXTradingController {

    @Autowired
    private FXTradingService fxTradingService;

    @PostMapping("/create")
    public ResponseEntity<?> createFXTrade(@RequestBody FXTradeRequest request) {
        try {
            var result = fxTradingService.createFXTrade(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "FX Trade created successfully",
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
    public ResponseEntity<?> getTradesByCurrencyAndStatus(
            @PathVariable String currency,
            @PathVariable String status) {
        try {
            List<FXTrade> trades = fxTradingService.getTradesByCurrencyAndStatus(currency, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "trades", trades,
                "count", trades.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/type/{tradeType}/status/{status}")
    public ResponseEntity<?> getTradesByTypeAndStatus(
            @PathVariable String tradeType,
            @PathVariable String status) {
        try {
            List<FXTrade> trades = fxTradingService.getTradesByTypeAndStatus(tradeType, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "trades", trades,
                "count", trades.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/counterparty/{counterparty}/status/{status}")
    public ResponseEntity<?> getTradesByCounterparty(
            @PathVariable String counterparty,
            @PathVariable String status) {
        try {
            List<FXTrade> trades = fxTradingService.getTradesByCounterparty(counterparty, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "trades", trades,
                "count", trades.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getTradingSummary(
            @RequestParam String currency,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            Map<String, Object> summary = fxTradingService.getTradingSummary(currency, startDate, endDate);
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

    @GetMapping("/pnl")
    public ResponseEntity<?> calculatePnL(
            @RequestParam String currency,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            Map<String, Object> pnl = fxTradingService.calculatePnL(currency, startDate, endDate);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "pnl", pnl
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/exposure")
    public ResponseEntity<?> getExposureAnalysis(@RequestParam String currency) {
        try {
            Map<String, Object> analysis = fxTradingService.getExposureAnalysis(currency);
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

    @PutMapping("/{tradeId}/status")
    public ResponseEntity<?> updateTradeStatus(
            @PathVariable UUID tradeId,
            @RequestParam String status,
            @RequestParam String updatedBy) {
        try {
            Map<String, Object> result = fxTradingService.updateTradeStatus(tradeId, status, updatedBy);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "FX Trade status updated successfully",
                "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/currency-exposure")
    public ResponseEntity<?> getCurrencyExposure() {
        try {
            Map<String, Object> exposure = fxTradingService.getCurrencyExposure();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "exposure", exposure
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
        return ResponseEntity.ok(Map.of("status", "FX Trading Service is healthy"));
    }
}
