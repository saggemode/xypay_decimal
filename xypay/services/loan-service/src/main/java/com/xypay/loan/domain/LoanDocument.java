package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loan_application_id", nullable = false)
    private UUID loanApplicationId;

    @Column(name = "document_type", nullable = false)
    private String documentType; // ID_PROOF, INCOME_PROOF, BANK_STATEMENT, EMPLOYMENT_LETTER, 
                                // COLLATERAL_DOCUMENT, GUARANTOR_DOCUMENT, etc.

    @Column(name = "document_name", nullable = false)
    private String documentName;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "document_status", nullable = false)
    private String documentStatus = "UPLOADED"; // UPLOADED, VERIFIED, REJECTED, EXPIRED

    @Column(name = "verification_status")
    private String verificationStatus = "PENDING"; // PENDING, VERIFIED, REJECTED, REQUIRES_REVIEW

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "verification_notes")
    private String verificationNotes;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = true;

    @Column(name = "is_original")
    private Boolean isOriginal = false;

    @Column(name = "document_hash")
    private String documentHash; // For integrity verification

    @Column(name = "ocr_data")
    private String ocrData; // Extracted text from OCR

    @Column(name = "metadata")
    private String metadata; // JSON metadata about the document

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
