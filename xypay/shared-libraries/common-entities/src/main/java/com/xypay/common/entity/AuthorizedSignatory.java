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
@Table(name = "authorized_signatories",
    indexes = {
        @Index(name = "idx_signatory_corporate", columnList = "corporate_customer_id"),
        @Index(name = "idx_signatory_email", columnList = "email"),
        @Index(name = "idx_signatory_status", columnList = "status")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AuthorizedSignatory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corporate_customer_id", nullable = false)
    private CorporateCustomer corporateCustomer;

    @Column(name = "first_name", length = 100, nullable = false)
    private String firstName;

    @Column(name = "last_name", length = 100, nullable = false)
    private String lastName;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "phone_number", length = 20, nullable = false)
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    @Column(name = "position", length = 100, nullable = false)
    private String position; // CEO, CFO, Director, etc.

    @Column(name = "authority_level", length = 20, nullable = false)
    private String authorityLevel; // PRIMARY, SECONDARY, LIMITED

    @Column(name = "signing_limit")
    private Double signingLimit;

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
    private SignatoryStatus status = SignatoryStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 20, nullable = false)
    private KYCStatus kycStatus = KYCStatus.PENDING;

    @Column(name = "kyc_verified_at")
    private LocalDateTime kycVerifiedAt;

    @Column(name = "kyc_verified_by")
    private String kycVerifiedBy;

    @Column(name = "id_document_type", length = 50)
    private String idDocumentType;

    @Column(name = "id_document_number", length = 100)
    private String idDocumentNumber;

    @Column(name = "id_document_expiry")
    private LocalDate idDocumentExpiry;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum Gender {
        MALE, FEMALE, OTHER
    }

    public enum SignatoryStatus {
        ACTIVE, INACTIVE, SUSPENDED, TERMINATED
    }

    public enum KYCStatus {
        PENDING, VERIFIED, REJECTED, EXPIRED
    }
}
