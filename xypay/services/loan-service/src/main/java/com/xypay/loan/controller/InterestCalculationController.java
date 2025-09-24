package com.xypay.loan.controller;

import com.xypay.loan.service.InterestCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/interest")
@CrossOrigin(origins = "*")
public class InterestCalculationController {

    @Autowired
    private InterestCalculationService interestCalculationService;

    @PostMapping("/calculate-monthly-payment")
    public ResponseEntity<?> calculateMonthlyPayment(@RequestParam BigDecimal principal,
                                                   @RequestParam BigDecimal annualRate,
                                                   @RequestParam Integer months) {
        try {
            BigDecimal monthlyRate = annualRate.divide(new BigDecimal("12"), 8, java.math.RoundingMode.HALF_UP);
            BigDecimal monthlyPayment = interestCalculationService.calculateMonthlyPayment(principal, monthlyRate, months);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "monthlyPayment", monthlyPayment,
                "totalAmount", monthlyPayment.multiply(new BigDecimal(months)),
                "totalInterest", monthlyPayment.multiply(new BigDecimal(months)).subtract(principal)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/calculate-accrued")
    public ResponseEntity<?> calculateInterestAccrued(@RequestParam BigDecimal principal,
                                                    @RequestParam BigDecimal rate,
                                                    @RequestParam String fromDate,
                                                    @RequestParam String toDate) {
        try {
            LocalDate from = LocalDate.parse(fromDate);
            LocalDate to = LocalDate.parse(toDate);
            BigDecimal accruedInterest = interestCalculationService.calculateInterestAccrued(principal, rate, from, to);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "accruedInterest", accruedInterest,
                "principal", principal,
                "rate", rate,
                "fromDate", fromDate,
                "toDate", toDate
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/calculate-late-fee")
    public ResponseEntity<?> calculateLatePaymentFee(@RequestParam BigDecimal overdueAmount,
                                                   @RequestParam BigDecimal lateFeeRate,
                                                   @RequestParam Integer daysOverdue) {
        try {
            BigDecimal lateFee = interestCalculationService.calculateLatePaymentFee(overdueAmount, lateFeeRate, daysOverdue);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "lateFee", lateFee,
                "overdueAmount", overdueAmount,
                "lateFeeRate", lateFeeRate,
                "daysOverdue", daysOverdue
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/calculate-early-penalty")
    public ResponseEntity<?> calculateEarlyPaymentPenalty(@RequestParam BigDecimal remainingPrincipal,
                                                        @RequestParam BigDecimal penaltyRate,
                                                        @RequestParam Integer monthsRemaining) {
        try {
            BigDecimal penalty = interestCalculationService.calculateEarlyPaymentPenalty(
                remainingPrincipal, penaltyRate, monthsRemaining);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "penalty", penalty,
                "remainingPrincipal", remainingPrincipal,
                "penaltyRate", penaltyRate,
                "monthsRemaining", monthsRemaining
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/calculate-effective-rate")
    public ResponseEntity<?> calculateEffectiveInterestRate(@RequestParam BigDecimal principal,
                                                          @RequestParam BigDecimal totalInterest,
                                                          @RequestParam Integer months) {
        try {
            BigDecimal effectiveRate = interestCalculationService.calculateEffectiveInterestRate(
                principal, totalInterest, months);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "effectiveRate", effectiveRate,
                "principal", principal,
                "totalInterest", totalInterest,
                "months", months
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "service", "interest-calculation-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
