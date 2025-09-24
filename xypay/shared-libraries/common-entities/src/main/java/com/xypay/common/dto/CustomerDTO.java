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
public class CustomerDTO {
    
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String status;
    private String kycStatus;
    private LocalDateTime kycVerifiedAt;
    private String kycVerifiedBy;
    private String riskRating;
    private String customerType;
    private String occupation;
    private Double annualIncome;
    private String sourceOfFunds;
    private String preferredLanguage;
    private Boolean marketingConsent;
    private Boolean dataProcessingConsent;
    private LocalDateTime lastLoginAt;
    private String profileImageUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for enhanced functionality
    private List<String> kycDocuments;
    private List<String> roles;
    private Boolean twoFactorEnabled;
    private LocalDateTime passwordExpiresAt;
    private Integer failedLoginAttempts;
    private Boolean accountLocked;
    private String complianceTier;
    private List<String> permissions;
}
