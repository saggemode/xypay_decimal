package com.xypay.customer.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.KYCDocumentDTO;
import com.xypay.common.entity.KYCDocument;
import com.xypay.customer.service.KYCService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class KYCController {

    private final KYCService kycService;

    @PostMapping("/documents/upload")
    public ResponseEntity<ApiResponse<KYCDocumentDTO>> uploadKYCDocument(
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) UUID corporateCustomerId,
            @RequestParam(required = false) UUID authorizedSignatoryId,
            @RequestParam KYCDocument.DocumentType documentType,
            @RequestParam("file") MultipartFile file) {
        
        log.info("Uploading KYC document: {} for customer: {}", documentType, customerId);
        ApiResponse<KYCDocumentDTO> response = kycService.uploadKYCDocument(customerId, corporateCustomerId, authorizedSignatoryId, documentType, file);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @PutMapping("/documents/{documentId}/verify")
    public ResponseEntity<ApiResponse<KYCDocumentDTO>> verifyKYCDocument(
            @PathVariable UUID documentId,
            @RequestParam KYCDocument.VerificationStatus verificationStatus,
            @RequestParam String verifiedBy,
            @RequestParam(required = false) String verificationNotes,
            @RequestParam(required = false) String rejectionReason) {
        
        log.info("Verifying KYC document: {} with status: {}", documentId, verificationStatus);
        ApiResponse<KYCDocumentDTO> response = kycService.verifyKYCDocument(documentId, verificationStatus, verifiedBy, verificationNotes, rejectionReason);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/customers/{customerId}/documents")
    public ResponseEntity<ApiResponse<List<KYCDocumentDTO>>> getCustomerKYCDocuments(@PathVariable UUID customerId) {
        log.info("Retrieving KYC documents for customer: {}", customerId);
        ApiResponse<List<KYCDocumentDTO>> response = kycService.getCustomerKYCDocuments(customerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/corporate-customers/{corporateCustomerId}/documents")
    public ResponseEntity<ApiResponse<List<KYCDocumentDTO>>> getCorporateCustomerKYCDocuments(@PathVariable UUID corporateCustomerId) {
        log.info("Retrieving KYC documents for corporate customer: {}", corporateCustomerId);
        ApiResponse<List<KYCDocumentDTO>> response = kycService.getCorporateCustomerKYCDocuments(corporateCustomerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/documents/pending")
    public ResponseEntity<ApiResponse<Page<KYCDocumentDTO>>> getPendingKYCDocuments(Pageable pageable) {
        log.info("Retrieving pending KYC documents");
        ApiResponse<Page<KYCDocumentDTO>> response = kycService.getPendingKYCDocuments(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/documents/manual-review")
    public ResponseEntity<ApiResponse<List<KYCDocumentDTO>>> getDocumentsRequiringManualReview() {
        log.info("Retrieving documents requiring manual review");
        ApiResponse<List<KYCDocumentDTO>> response = kycService.getDocumentsRequiringManualReview();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/documents/expired")
    public ResponseEntity<ApiResponse<List<KYCDocumentDTO>>> getExpiredDocuments() {
        log.info("Retrieving expired documents");
        ApiResponse<List<KYCDocumentDTO>> response = kycService.getExpiredDocuments();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/customers/{customerId}/tier")
    public ResponseEntity<ApiResponse<String>> updateCustomerKYCTier(@PathVariable UUID customerId, 
                                                                   @RequestParam String newTier) {
        log.info("Updating KYC tier for customer: {} to {}", customerId, newTier);
        ApiResponse<String> response = kycService.updateCustomerKYCTier(customerId, newTier);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("KYC Service is healthy");
    }
}
