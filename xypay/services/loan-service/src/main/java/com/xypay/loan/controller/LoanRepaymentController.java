package com.xypay.loan.controller;

import com.xypay.loan.domain.LoanRepaymentSchedule;
import com.xypay.loan.service.LoanRepaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/repayment")
@CrossOrigin(origins = "*")
public class LoanRepaymentController {

    @Autowired
    private LoanRepaymentService loanRepaymentService;

    @PostMapping("/loans/{loanId}/generate-schedule")
    public ResponseEntity<?> generateRepaymentSchedule(@PathVariable UUID loanId) {
        try {
            List<LoanRepaymentSchedule> schedule = loanRepaymentService.generateRepaymentSchedule(loanId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "schedule", schedule
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/schedule")
    public ResponseEntity<?> getRepaymentSchedule(@PathVariable UUID loanId) {
        try {
            List<LoanRepaymentSchedule> schedule = loanRepaymentService.getRepaymentSchedule(loanId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "schedule", schedule
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/pending")
    public ResponseEntity<?> getPendingPayments(@PathVariable UUID loanId) {
        try {
            List<LoanRepaymentSchedule> payments = loanRepaymentService.getPendingPayments(loanId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payments", payments
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/overdue")
    public ResponseEntity<?> getOverduePayments(@PathVariable UUID loanId) {
        try {
            List<LoanRepaymentSchedule> payments = loanRepaymentService.getOverduePayments(loanId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payments", payments
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/overdue")
    public ResponseEntity<?> getAllOverduePayments() {
        try {
            List<LoanRepaymentSchedule> payments = loanRepaymentService.getOverduePayments();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payments", payments
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/loans/{loanId}/payments/{installmentNumber}")
    public ResponseEntity<?> processPayment(@PathVariable UUID loanId,
                                          @PathVariable Integer installmentNumber,
                                          @RequestParam BigDecimal paymentAmount,
                                          @RequestParam String paymentMethod) {
        try {
            LoanRepaymentSchedule payment = loanRepaymentService.processPayment(
                loanId, installmentNumber, paymentAmount, paymentMethod);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payment", payment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/loans/{loanId}/payments/{installmentNumber}/partial")
    public ResponseEntity<?> processPartialPayment(@PathVariable UUID loanId,
                                                 @PathVariable Integer installmentNumber,
                                                 @RequestParam BigDecimal paymentAmount,
                                                 @RequestParam String paymentMethod) {
        try {
            LoanRepaymentSchedule payment = loanRepaymentService.processPartialPayment(
                loanId, installmentNumber, paymentAmount, paymentMethod);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payment", payment
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/mark-overdue")
    public ResponseEntity<?> markOverduePayments() {
        try {
            loanRepaymentService.markOverduePayments();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Overdue payments marked successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/payments/{installmentNumber}/late-fee")
    public ResponseEntity<?> calculateLatePaymentFee(@PathVariable UUID loanId,
                                                   @PathVariable Integer installmentNumber) {
        try {
            BigDecimal lateFee = loanRepaymentService.calculateLatePaymentFee(loanId, installmentNumber);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "lateFee", lateFee
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/payments/{installmentNumber}/early-penalty")
    public ResponseEntity<?> calculateEarlyPaymentPenalty(@PathVariable UUID loanId,
                                                        @PathVariable Integer installmentNumber) {
        try {
            BigDecimal penalty = loanRepaymentService.calculateEarlyPaymentPenalty(loanId, installmentNumber);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "penalty", penalty
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/history")
    public ResponseEntity<?> getPaymentHistory(@PathVariable UUID loanId) {
        try {
            List<LoanRepaymentSchedule> history = loanRepaymentService.getPaymentHistory(loanId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "history", history
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/summary")
    public ResponseEntity<?> getPaymentSummary(@PathVariable UUID loanId) {
        try {
            BigDecimal totalOutstanding = loanRepaymentService.getTotalOutstandingAmount(loanId);
            BigDecimal totalOverdue = loanRepaymentService.getTotalOverdueAmount(loanId);
            BigDecimal totalPaid = loanRepaymentService.getTotalPaidAmount(loanId);
            Long pendingCount = loanRepaymentService.getPendingPaymentCount(loanId);
            Long overdueCount = loanRepaymentService.getOverduePaymentCount(loanId);
            Long paidCount = loanRepaymentService.getPaidPaymentCount(loanId);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "summary", Map.of(
                    "totalOutstanding", totalOutstanding,
                    "totalOverdue", totalOverdue,
                    "totalPaid", totalPaid,
                    "pendingCount", pendingCount,
                    "overdueCount", overdueCount,
                    "paidCount", paidCount
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/loans/{loanId}/reschedule")
    public ResponseEntity<?> reschedulePayments(@PathVariable UUID loanId,
                                              @RequestParam Integer newTenureMonths) {
        try {
            loanRepaymentService.reschedulePayments(loanId, newTenureMonths);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Payments rescheduled successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/loans/{loanId}/grace-period")
    public ResponseEntity<?> applyGracePeriod(@PathVariable UUID loanId,
                                            @RequestParam Integer gracePeriodDays) {
        try {
            loanRepaymentService.applyGracePeriod(loanId, gracePeriodDays);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Grace period applied successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/loans/{loanId}/payments/date-range")
    public ResponseEntity<?> getPaymentsByDateRange(@PathVariable UUID loanId,
                                                  @RequestParam String startDate,
                                                  @RequestParam String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            List<LoanRepaymentSchedule> payments = loanRepaymentService.getPaymentsByDateRange(loanId, start, end);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payments", payments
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
            "service", "loan-repayment-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
