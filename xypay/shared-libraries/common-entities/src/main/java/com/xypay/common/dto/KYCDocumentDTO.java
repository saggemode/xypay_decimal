package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KYCDocumentDTO {
    
    private String id;
    private String customerId;
    private String corporateCustomerId;
    private String authorizedSignatoryId;
    private String documentType;
    private String documentName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private String fileHash;
    private String verificationStatus;
    private LocalDateTime verifiedAt;
    private String verifiedBy;
    private String rejectionReason;
    private LocalDateTime expiryDate;
    private String documentNumber;
    private String issuingAuthority;
    private LocalDateTime issuedDate;
    private String verificationNotes;
    private String ocrData;
    private Double confidenceScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
