package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "kyc_documents",
    indexes = {
        @Index(name = "idx_kyc_customer", columnList = "customer_id"),
        @Index(name = "idx_kyc_corporate", columnList = "corporate_customer_id"),
        @Index(name = "idx_kyc_document_type", columnList = "document_type"),
        @Index(name = "idx_kyc_status", columnList = "verification_status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class KYCDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corporate_customer_id")
    private CorporateCustomer corporateCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authorized_signatory_id")
    private AuthorizedSignatory authorizedSignatory;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", length = 50, nullable = false)
    private DocumentType documentType;

    @Column(name = "document_name", length = 255, nullable = false)
    private String documentName;

    @Column(name = "file_path", length = 500, nullable = false)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "file_hash", length = 255)
    private String fileHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", length = 20, nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "document_number", length = 100)
    private String documentNumber;

    @Column(name = "issuing_authority", length = 255)
    private String issuingAuthority;

    @Column(name = "issued_date")
    private LocalDateTime issuedDate;

    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    @Column(name = "ocr_data", columnDefinition = "TEXT")
    private String ocrData; // Extracted text from OCR

    @Column(name = "confidence_score")
    private Double confidenceScore; // OCR confidence score

    public enum DocumentType {
        // Individual documents
        NATIONAL_ID,
        PASSPORT,
        DRIVERS_LICENSE,
        UTILITY_BILL,
        BANK_STATEMENT,
        EMPLOYMENT_LETTER,
        INCOME_CERTIFICATE,
        TAX_CERTIFICATE,
        
        // Corporate documents
        CERTIFICATE_OF_INCORPORATION,
        ARTICLES_OF_ASSOCIATION,
        MEMORANDUM_OF_ASSOCIATION,
        BUSINESS_LICENSE,
        TAX_REGISTRATION_CERTIFICATE,
        AUDITED_FINANCIAL_STATEMENTS,
        BOARD_RESOLUTION,
        POWER_OF_ATTORNEY,
        COMPANY_PROFILE,
        BANK_REFERENCE_LETTER,
        
        // Additional documents
        PROOF_OF_ADDRESS,
        PROOF_OF_INCOME,
        REFERENCE_LETTER,
        OTHER
    }

    public enum VerificationStatus {
        PENDING,
        VERIFIED,
        REJECTED,
        EXPIRED,
        UNDER_REVIEW,
        REQUIRES_MANUAL_REVIEW
    }
}
