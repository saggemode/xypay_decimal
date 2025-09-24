package com.xypay.loan.controller;

import com.xypay.loan.dto.*;
import com.xypay.loan.service.LoanService;
import com.xypay.loan.service.CreditScoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loans")
@CrossOrigin(origins = "*")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @Autowired
    private CreditScoringService creditScoringService;

    @PostMapping("/apply")
    public ResponseEntity<?> submitLoanApplication(@Valid @RequestBody LoanApplicationRequest request) {
        try {
            var response = loanService.submitLoanApplication(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/applications/{applicationId}/approve")
    public ResponseEntity<?> approveLoanApplication(@PathVariable UUID applicationId) {
        try {
            var response = loanService.approveLoanApplication(applicationId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/applications/{applicationId}/reject")
    public ResponseEntity<?> rejectLoanApplication(@PathVariable UUID applicationId, 
                                                 @RequestParam String reason) {
        try {
            var response = loanService.rejectLoanApplication(applicationId, reason);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{loanId}/disburse")
    public ResponseEntity<?> disburseLoan(@PathVariable UUID loanId) {
        try {
            var response = loanService.disburseLoan(loanId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/payments")
    public ResponseEntity<?> processLoanPayment(@Valid @RequestBody LoanPaymentRequest request) {
        try {
            var response = loanService.processLoanPayment(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<?> getLoan(@PathVariable UUID loanId) {
        try {
            var loan = loanService.getLoan(loanId);
            return ResponseEntity.ok(loan);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getCustomerLoans(@PathVariable UUID customerId) {
        try {
            var loans = loanService.getCustomerLoans(customerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "loans", loans
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{loanId}/payments")
    public ResponseEntity<?> getLoanPayments(@PathVariable UUID loanId) {
        try {
            var payments = loanService.getLoanPayments(loanId);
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

    @PostMapping("/credit-score")
    public ResponseEntity<?> calculateCreditScore(@Valid @RequestBody CreditScoreRequest request) {
        try {
            var result = creditScoringService.calculateCreditScore(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "creditScore", result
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
            "service", "loan-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
