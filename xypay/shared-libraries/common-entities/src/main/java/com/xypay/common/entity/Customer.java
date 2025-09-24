package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "customers", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"email", "phone_number"}),
    indexes = {
        @Index(name = "idx_customer_email", columnList = "email"),
        @Index(name = "idx_customer_phone", columnList = "phone_number"),
        @Index(name = "idx_customer_status", columnList = "status"),
        @Index(name = "idx_customer_kyc", columnList = "kyc_status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Customer extends BaseEntity {

    @Column(name = "first_name", length = 100, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 100, nullable = false)
    private String lastName;

    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    @Column(name = "phone_number", length = 20, nullable = false, unique = true)
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 20, nullable = false)
    private KYCStatus kycStatus = KYCStatus.PENDING;

    @Column(name = "kyc_verified_at")
    private LocalDateTime kycVerifiedAt;

    @Column(name = "kyc_verified_by")
    private String kycVerifiedBy;

    @Column(name = "risk_rating", length = 10)
    private String riskRating = "LOW";

    @Column(name = "customer_type", length = 20, nullable = false)
    private String customerType = "INDIVIDUAL"; // INDIVIDUAL, CORPORATE, SME

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "annual_income")
    private Double annualIncome;

    @Column(name = "source_of_funds", length = 100)
    private String sourceOfFunds;

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage = "en";

    @Column(name = "marketing_consent")
    private Boolean marketingConsent = false;

    @Column(name = "data_processing_consent")
    private Boolean dataProcessingConsent = true;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum Gender {
        MALE, FEMALE, OTHER
    }

    public enum CustomerStatus {
        ACTIVE, INACTIVE, SUSPENDED, CLOSED
    }

    public enum KYCStatus {
        PENDING, VERIFIED, REJECTED, EXPIRED
    }
}
