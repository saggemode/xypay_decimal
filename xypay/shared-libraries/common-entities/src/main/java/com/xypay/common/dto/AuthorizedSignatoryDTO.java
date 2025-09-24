package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthorizedSignatoryDTO {
    
    private String id;
    private String corporateCustomerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String position;
    private String authorityLevel;
    private Double signingLimit;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String status;
    private String kycStatus;
    private LocalDateTime kycVerifiedAt;
    private String kycVerifiedBy;
    private String idDocumentType;
    private String idDocumentNumber;
    private LocalDate idDocumentExpiry;
    private String profileImageUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
