package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "corporate_customers",
    uniqueConstraints = @UniqueConstraint(columnNames = {"registration_number", "tax_id"}),
    indexes = {
        @Index(name = "idx_corporate_registration", columnList = "registration_number"),
        @Index(name = "idx_corporate_tax_id", columnList = "tax_id"),
        @Index(name = "idx_corporate_status", columnList = "status"),
        @Index(name = "idx_corporate_kyc", columnList = "kyc_status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CorporateCustomer extends BaseEntity {

    @Column(name = "company_name", length = 255, nullable = false)
    private String companyName;

    @Column(name = "legal_name", length = 255, nullable = false)
    private String legalName;

    @Column(name = "registration_number", length = 50, nullable = false, unique = true)
    private String registrationNumber;

    @Column(name = "tax_id", length = 50, nullable = false, unique = true)
    private String taxId;

    @Column(name = "business_type", length = 100, nullable = false)
    private String businessType; // LLC, Corporation, Partnership, etc.

    @Column(name = "industry", length = 100)
    private String industry;

    @Column(name = "company_size", length = 20)
    private String companySize; // SMALL, MEDIUM, LARGE, ENTERPRISE

    @Column(name = "incorporation_date")
    private LocalDate incorporationDate;

    @Column(name = "business_address", columnDefinition = "TEXT")
    private String businessAddress;

    @Column(name = "business_city", length = 100)
    private String businessCity;

    @Column(name = "business_state", length = 100)
    private String businessState;

    @Column(name = "business_country", length = 100)
    private String businessCountry;

    @Column(name = "business_postal_code", length = 20)
    private String businessPostalCode;

    @Column(name = "website", length = 255)
    private String website;

    @Column(name = "annual_revenue")
    private Double annualRevenue;

    @Column(name = "number_of_employees")
    private Integer numberOfEmployees;

    @Column(name = "business_description", columnDefinition = "TEXT")
    private String businessDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private CorporateStatus status = CorporateStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 20, nullable = false)
    private KYCStatus kycStatus = KYCStatus.PENDING;

    @Column(name = "kyc_verified_at")
    private LocalDateTime kycVerifiedAt;

    @Column(name = "kyc_verified_by")
    private String kycVerifiedBy;

    @Column(name = "risk_rating", length = 10)
    private String riskRating = "MEDIUM";

    @Column(name = "compliance_tier", length = 20)
    private String complianceTier = "STANDARD";

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage = "en";

    @Column(name = "marketing_consent")
    private Boolean marketingConsent = false;

    @Column(name = "data_processing_consent")
    private Boolean dataProcessingConsent = true;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "corporateCustomer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AuthorizedSignatory> authorizedSignatories;

    @OneToMany(mappedBy = "corporateCustomer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CorporateDocument> documents;

    public enum CorporateStatus {
        ACTIVE, INACTIVE, SUSPENDED, CLOSED, UNDER_REVIEW
    }

    public enum KYCStatus {
        PENDING, VERIFIED, REJECTED, EXPIRED, UNDER_REVIEW
    }
}
