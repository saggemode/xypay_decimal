package com.xypay.customer.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.KYCDocumentDTO;
import com.xypay.common.entity.Customer;
import com.xypay.common.entity.CorporateCustomer;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.common.entity.KYCDocument;
import com.xypay.customer.repository.CustomerRepository;
import com.xypay.customer.repository.CorporateCustomerRepository;
import com.xypay.customer.repository.KYCDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class KYCService {

    private final KYCDocumentRepository kycDocumentRepository;
    private final CustomerRepository customerRepository;
    private final CorporateCustomerRepository corporateCustomerRepository;
    private final CustomerLifecycleService lifecycleService;

    public ApiResponse<KYCDocumentDTO> uploadKYCDocument(UUID customerId, UUID corporateCustomerId, 
                                                       UUID authorizedSignatoryId, 
                                                       KYCDocument.DocumentType documentType, 
                                                       MultipartFile file) {
        try {
            log.info("Uploading KYC document: {} for customer: {}", documentType, customerId);
            
            // Validate file
            if (file.isEmpty()) {
                return ApiResponse.error("File is empty", "EMPTY_FILE");
            }
            
            // Check if document already exists for this type
            if (customerId != null) {
                Optional<KYCDocument> existingDoc = kycDocumentRepository
                    .findActiveByCustomerIdAndDocumentType(customerId, documentType);
                if (existingDoc.isPresent()) {
                    return ApiResponse.error("Document of this type already exists", "DOCUMENT_EXISTS");
                }
            } else if (corporateCustomerId != null) {
                Optional<KYCDocument> existingDoc = kycDocumentRepository
                    .findActiveByCorporateCustomerIdAndDocumentType(corporateCustomerId, documentType);
                if (existingDoc.isPresent()) {
                    return ApiResponse.error("Document of this type already exists", "DOCUMENT_EXISTS");
                }
            }

            // Create KYC document entity
            KYCDocument kycDocument = new KYCDocument();
            if (customerId != null) {
                Optional<Customer> customer = customerRepository.findById(customerId);
                if (customer.isEmpty()) {
                    return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
                }
                kycDocument.setCustomer(customer.get());
            }
            
            if (corporateCustomerId != null) {
                Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
                if (corporateCustomer.isEmpty()) {
                    return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
                }
                kycDocument.setCorporateCustomer(corporateCustomer.get());
            }
            
            if (authorizedSignatoryId != null) {
                // Set authorized signatory if provided
                // This would require AuthorizedSignatoryRepository injection
            }
            
            kycDocument.setDocumentType(documentType);
            kycDocument.setDocumentName(file.getOriginalFilename());
            kycDocument.setFilePath("/uploads/kyc/" + UUID.randomUUID() + "_" + file.getOriginalFilename());
            kycDocument.setFileSize(file.getSize());
            kycDocument.setMimeType(file.getContentType());
            kycDocument.setVerificationStatus(KYCDocument.VerificationStatus.PENDING);
            kycDocument.setCreatedAt(LocalDateTime.now());
            
            KYCDocument savedDocument = kycDocumentRepository.save(kycDocument);
            
            // Record lifecycle event
            CustomerLifecycleEvent.EventType eventType = customerId != null ? 
                CustomerLifecycleEvent.EventType.KYC_DOCUMENTS_SUBMITTED :
                CustomerLifecycleEvent.EventType.KYC_DOCUMENTS_SUBMITTED;
                
            lifecycleService.recordEvent(
                customerId,
                corporateCustomerId,
                eventType,
                "KYC document uploaded: " + documentType.name(),
                null,
                "PENDING",
                "SYSTEM",
                "Document upload",
                false,
                false
            );
            
            KYCDocumentDTO responseDTO = mapToDTO(savedDocument);
            return ApiResponse.success(responseDTO, "KYC document uploaded successfully");
            
        } catch (Exception e) {
            log.error("Error uploading KYC document: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to upload KYC document: " + e.getMessage());
        }
    }

    public ApiResponse<KYCDocumentDTO> verifyKYCDocument(UUID documentId, 
                                                        KYCDocument.VerificationStatus verificationStatus, 
                                                        String verifiedBy, 
                                                        String verificationNotes, 
                                                        String rejectionReason) {
        try {
            log.info("Verifying KYC document: {} with status: {}", documentId, verificationStatus);
            
            Optional<KYCDocument> kycDocument = kycDocumentRepository.findById(documentId);
            if (kycDocument.isEmpty() || kycDocument.get().getIsDeleted()) {
                return ApiResponse.error("KYC document not found", "DOCUMENT_NOT_FOUND");
            }

            KYCDocument document = kycDocument.get();
            KYCDocument.VerificationStatus previousStatus = document.getVerificationStatus();
            
            document.setVerificationStatus(verificationStatus);
            document.setVerifiedBy(verifiedBy);
            document.setVerificationNotes(verificationNotes);
            document.setRejectionReason(rejectionReason);
            
            if (verificationStatus == KYCDocument.VerificationStatus.VERIFIED) {
                document.setVerifiedAt(LocalDateTime.now());
            }
            
            document.setUpdatedAt(LocalDateTime.now());
            
            KYCDocument savedDocument = kycDocumentRepository.save(document);
            
            // Record lifecycle event
            CustomerLifecycleEvent.EventType eventType = verificationStatus == KYCDocument.VerificationStatus.VERIFIED ?
                CustomerLifecycleEvent.EventType.KYC_VERIFIED :
                CustomerLifecycleEvent.EventType.KYC_REJECTED;
                
            lifecycleService.recordEvent(
                document.getCustomer() != null ? document.getCustomer().getId() : null,
                document.getCorporateCustomer() != null ? document.getCorporateCustomer().getId() : null,
                eventType,
                "KYC document verification: " + verificationStatus.name(),
                previousStatus.name(),
                verificationStatus.name(),
                verifiedBy,
                "Document verification",
                false,
                false
            );
            
            // Update customer KYC status if all documents are verified
            updateCustomerKYCStatus(document);
            
            KYCDocumentDTO responseDTO = mapToDTO(savedDocument);
            return ApiResponse.success(responseDTO, "KYC document verification completed");
            
        } catch (Exception e) {
            log.error("Error verifying KYC document: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to verify KYC document: " + e.getMessage());
        }
    }

    public ApiResponse<List<KYCDocumentDTO>> getCustomerKYCDocuments(UUID customerId) {
        try {
            List<KYCDocument> documents = kycDocumentRepository.findActiveByCustomerId(customerId);
            List<KYCDocumentDTO> documentDTOs = documents.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(documentDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving KYC documents: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve KYC documents: " + e.getMessage());
        }
    }

    public ApiResponse<List<KYCDocumentDTO>> getCorporateCustomerKYCDocuments(UUID corporateCustomerId) {
        try {
            List<KYCDocument> documents = kycDocumentRepository.findActiveByCorporateCustomerId(corporateCustomerId);
            List<KYCDocumentDTO> documentDTOs = documents.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(documentDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate KYC documents: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve KYC documents: " + e.getMessage());
        }
    }

    public ApiResponse<Page<KYCDocumentDTO>> getPendingKYCDocuments(Pageable pageable) {
        try {
            Page<KYCDocument> documents = kycDocumentRepository.findActiveByVerificationStatus(
                KYCDocument.VerificationStatus.PENDING, pageable);
            Page<KYCDocumentDTO> documentDTOs = documents.map(this::mapToDTO);
            return ApiResponse.success(documentDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving pending KYC documents: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve pending KYC documents: " + e.getMessage());
        }
    }

    public ApiResponse<List<KYCDocumentDTO>> getDocumentsRequiringManualReview() {
        try {
            List<KYCDocument> documents = kycDocumentRepository.findDocumentsRequiringManualReview();
            List<KYCDocumentDTO> documentDTOs = documents.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(documentDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving documents requiring manual review: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve documents: " + e.getMessage());
        }
    }

    public ApiResponse<List<KYCDocumentDTO>> getExpiredDocuments() {
        try {
            List<KYCDocument> documents = kycDocumentRepository.findExpiredDocuments(LocalDateTime.now());
            List<KYCDocumentDTO> documentDTOs = documents.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(documentDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving expired documents: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve expired documents: " + e.getMessage());
        }
    }

    public ApiResponse<String> updateCustomerKYCTier(UUID customerId, String newTier) {
        try {
            Optional<Customer> customer = customerRepository.findById(customerId);
            if (customer.isEmpty() || customer.get().getIsDeleted()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }

            Customer existingCustomer = customer.get();
            String previousTier = existingCustomer.getRiskRating(); // Using riskRating as tier for now
            
            existingCustomer.setRiskRating(newTier);
            existingCustomer.setUpdatedAt(LocalDateTime.now());
            
            customerRepository.save(existingCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                customerId,
                null,
                CustomerLifecycleEvent.EventType.KYC_TIER_UPGRADED,
                "KYC tier updated to: " + newTier,
                previousTier,
                newTier,
                "SYSTEM",
                "Tier update",
                false,
                false
            );
            
            return ApiResponse.success(newTier, "KYC tier updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating KYC tier: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update KYC tier: " + e.getMessage());
        }
    }

    // Helper methods
    private void updateCustomerKYCStatus(KYCDocument document) {
        try {
            if (document.getCustomer() != null) {
                Customer customer = document.getCustomer();
                List<KYCDocument> allDocuments = kycDocumentRepository.findActiveByCustomerId(customer.getId());
                
                boolean allVerified = allDocuments.stream()
                    .allMatch(doc -> doc.getVerificationStatus() == KYCDocument.VerificationStatus.VERIFIED);
                
                if (allVerified) {
                    customer.setKycStatus(Customer.KYCStatus.VERIFIED);
                    customer.setKycVerifiedAt(LocalDateTime.now());
                    customer.setKycVerifiedBy("SYSTEM");
                    customerRepository.save(customer);
                    
                    // Record lifecycle event
                    lifecycleService.recordEvent(
                        customer.getId(),
                        null,
                        CustomerLifecycleEvent.EventType.KYC_VERIFIED,
                        "All KYC documents verified",
                        customer.getKycStatus().name(),
                        "VERIFIED",
                        "SYSTEM",
                        "Automatic verification",
                        true,
                        false
                    );
                }
            } else if (document.getCorporateCustomer() != null) {
                CorporateCustomer corporateCustomer = document.getCorporateCustomer();
                List<KYCDocument> allDocuments = kycDocumentRepository.findActiveByCorporateCustomerId(corporateCustomer.getId());
                
                boolean allVerified = allDocuments.stream()
                    .allMatch(doc -> doc.getVerificationStatus() == KYCDocument.VerificationStatus.VERIFIED);
                
                if (allVerified) {
                    corporateCustomer.setKycStatus(CorporateCustomer.KYCStatus.VERIFIED);
                    corporateCustomer.setKycVerifiedAt(LocalDateTime.now());
                    corporateCustomer.setKycVerifiedBy("SYSTEM");
                    corporateCustomerRepository.save(corporateCustomer);
                    
                    // Record lifecycle event
                    lifecycleService.recordEvent(
                        null,
                        corporateCustomer.getId(),
                        CustomerLifecycleEvent.EventType.KYC_VERIFIED,
                        "All corporate KYC documents verified",
                        corporateCustomer.getKycStatus().name(),
                        "VERIFIED",
                        "SYSTEM",
                        "Automatic verification",
                        true,
                        false
                    );
                }
            }
        } catch (Exception e) {
            log.error("Error updating customer KYC status: {}", e.getMessage(), e);
        }
    }

    private KYCDocumentDTO mapToDTO(KYCDocument document) {
        return KYCDocumentDTO.builder()
            .id(document.getId().toString())
            .customerId(document.getCustomer() != null ? document.getCustomer().getId().toString() : null)
            .corporateCustomerId(document.getCorporateCustomer() != null ? document.getCorporateCustomer().getId().toString() : null)
            .authorizedSignatoryId(document.getAuthorizedSignatory() != null ? document.getAuthorizedSignatory().getId().toString() : null)
            .documentType(document.getDocumentType().name())
            .documentName(document.getDocumentName())
            .filePath(document.getFilePath())
            .fileSize(document.getFileSize())
            .mimeType(document.getMimeType())
            .fileHash(document.getFileHash())
            .verificationStatus(document.getVerificationStatus().name())
            .verifiedAt(document.getVerifiedAt())
            .verifiedBy(document.getVerifiedBy())
            .rejectionReason(document.getRejectionReason())
            .expiryDate(document.getExpiryDate())
            .documentNumber(document.getDocumentNumber())
            .issuingAuthority(document.getIssuingAuthority())
            .issuedDate(document.getIssuedDate())
            .verificationNotes(document.getVerificationNotes())
            .ocrData(document.getOcrData())
            .confidenceScore(document.getConfidenceScore())
            .createdAt(document.getCreatedAt())
            .updatedAt(document.getUpdatedAt())
            .build();
    }
}
