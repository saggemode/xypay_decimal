package com.xypay.loan.controller;

import com.xypay.loan.domain.LoanProduct;
import com.xypay.loan.dto.LoanProductRequest;
import com.xypay.loan.service.LoanProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-products")
@CrossOrigin(origins = "*")
public class LoanProductController {

    @Autowired
    private LoanProductService loanProductService;

    @PostMapping
    public ResponseEntity<?> createLoanProduct(@Valid @RequestBody LoanProductRequest request) {
        try {
            LoanProduct product = loanProductService.createLoanProduct(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllLoanProducts(@RequestParam(required = false) String loanType,
                                              @RequestParam(required = false) Boolean isActive) {
        try {
            List<LoanProduct> products = loanProductService.getAllLoanProducts(loanType, isActive);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "products", products
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getLoanProduct(@PathVariable UUID productId) {
        try {
            LoanProduct product = loanProductService.getLoanProduct(productId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/code/{productCode}")
    public ResponseEntity<?> getLoanProductByCode(@PathVariable String productCode) {
        try {
            LoanProduct product = loanProductService.getLoanProductByCode(productCode);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateLoanProduct(@PathVariable UUID productId,
                                             @Valid @RequestBody LoanProductRequest request) {
        try {
            LoanProduct product = loanProductService.updateLoanProduct(productId, request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> deleteLoanProduct(@PathVariable UUID productId) {
        try {
            loanProductService.deleteLoanProduct(productId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Loan product deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{productId}/activate")
    public ResponseEntity<?> activateLoanProduct(@PathVariable UUID productId) {
        try {
            LoanProduct product = loanProductService.activateLoanProduct(productId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/{productId}/deactivate")
    public ResponseEntity<?> deactivateLoanProduct(@PathVariable UUID productId) {
        try {
            LoanProduct product = loanProductService.deactivateLoanProduct(productId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "product", product
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/eligible")
    public ResponseEntity<?> getEligibleProducts(@RequestParam String loanType,
                                               @RequestParam String amount,
                                               @RequestParam String creditScore) {
        try {
            List<LoanProduct> products = loanProductService.getEligibleProducts(
                loanType, amount, creditScore);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "products", products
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
            "service", "loan-product-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
