package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CorporateCustomerDTO {
    
    private String id;
    private String companyName;
    private String legalName;
    private String registrationNumber;
    private String taxId;
    private String businessType;
    private String industry;
    private String companySize;
    private LocalDate incorporationDate;
    private String businessAddress;
    private String businessCity;
    private String businessState;
    private String businessCountry;
    private String businessPostalCode;
    private String website;
    private Double annualRevenue;
    private Integer numberOfEmployees;
    private String businessDescription;
    private String status;
    private String kycStatus;
    private LocalDateTime kycVerifiedAt;
    private String kycVerifiedBy;
    private String riskRating;
    private String complianceTier;
    private String preferredLanguage;
    private Boolean marketingConsent;
    private Boolean dataProcessingConsent;
    private LocalDateTime lastLoginAt;
    private String logoUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields
    private List<AuthorizedSignatoryDTO> authorizedSignatories;
    private List<String> corporateDocuments;
    private List<String> roles;
    private Boolean twoFactorEnabled;
    private LocalDateTime passwordExpiresAt;
    private Integer failedLoginAttempts;
    private Boolean accountLocked;
    private List<String> permissions;
}
