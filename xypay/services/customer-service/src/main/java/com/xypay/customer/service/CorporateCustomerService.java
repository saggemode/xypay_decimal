package com.xypay.customer.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AuthorizedSignatoryDTO;
import com.xypay.common.dto.CorporateCustomerDTO;
import com.xypay.common.entity.AuthorizedSignatory;
import com.xypay.common.entity.CorporateCustomer;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.customer.repository.AuthorizedSignatoryRepository;
import com.xypay.customer.repository.CorporateCustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CorporateCustomerService {

    private final CorporateCustomerRepository corporateCustomerRepository;
    private final AuthorizedSignatoryRepository authorizedSignatoryRepository;
    private final CustomerLifecycleService lifecycleService;

    public ApiResponse<CorporateCustomerDTO> createCorporateCustomer(CorporateCustomerDTO corporateCustomerDTO) {
        try {
            log.info("Creating new corporate customer: {}", corporateCustomerDTO.getCompanyName());
            
            // Check if corporate customer already exists
            if (corporateCustomerRepository.findByRegistrationNumber(corporateCustomerDTO.getRegistrationNumber()).isPresent()) {
                return ApiResponse.error("Corporate customer with registration number already exists", "CORPORATE_EXISTS");
            }
            
            if (corporateCustomerRepository.findByTaxId(corporateCustomerDTO.getTaxId()).isPresent()) {
                return ApiResponse.error("Corporate customer with tax ID already exists", "TAX_ID_EXISTS");
            }

            CorporateCustomer corporateCustomer = mapToEntity(corporateCustomerDTO);
            corporateCustomer.setStatus(CorporateCustomer.CorporateStatus.ACTIVE);
            corporateCustomer.setKycStatus(CorporateCustomer.KYCStatus.PENDING);
            corporateCustomer.setCreatedAt(LocalDateTime.now());
            
            CorporateCustomer savedCorporateCustomer = corporateCustomerRepository.save(corporateCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                savedCorporateCustomer.getId(),
                CustomerLifecycleEvent.EventType.CORPORATE_REGISTERED,
                "Corporate customer registered successfully",
                null,
                savedCorporateCustomer.getStatus().name(),
                "SYSTEM",
                "Corporate registration",
                false,
                false
            );
            
            CorporateCustomerDTO responseDTO = mapToDTO(savedCorporateCustomer);
            return ApiResponse.success(responseDTO, "Corporate customer created successfully");
            
        } catch (Exception e) {
            log.error("Error creating corporate customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to create corporate customer: " + e.getMessage());
        }
    }

    public ApiResponse<CorporateCustomerDTO> getCorporateCustomerById(UUID corporateCustomerId) {
        try {
            Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
            if (corporateCustomer.isEmpty() || corporateCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }
            
            CorporateCustomerDTO corporateCustomerDTO = mapToDTO(corporateCustomer.get());
            return ApiResponse.success(corporateCustomerDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve corporate customer: " + e.getMessage());
        }
    }

    public ApiResponse<CorporateCustomerDTO> getCorporateCustomerByRegistrationNumber(String registrationNumber) {
        try {
            Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findActiveByRegistrationNumber(registrationNumber);
            if (corporateCustomer.isEmpty()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }
            
            CorporateCustomerDTO corporateCustomerDTO = mapToDTO(corporateCustomer.get());
            return ApiResponse.success(corporateCustomerDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate customer by registration number: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve corporate customer: " + e.getMessage());
        }
    }

    public ApiResponse<CorporateCustomerDTO> updateCorporateCustomer(UUID corporateCustomerId, CorporateCustomerDTO corporateCustomerDTO) {
        try {
            Optional<CorporateCustomer> existingCorporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
            if (existingCorporateCustomer.isEmpty() || existingCorporateCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }

            CorporateCustomer corporateCustomer = existingCorporateCustomer.get();
            String previousStatus = corporateCustomer.getStatus().name();
            
            // Update fields
            updateCorporateCustomerFields(corporateCustomer, corporateCustomerDTO);
            corporateCustomer.setUpdatedAt(LocalDateTime.now());
            
            CorporateCustomer savedCorporateCustomer = corporateCustomerRepository.save(corporateCustomer);
            
            // Record lifecycle event if status changed
            if (!previousStatus.equals(savedCorporateCustomer.getStatus().name())) {
                lifecycleService.recordEvent(
                    null,
                    savedCorporateCustomer.getId(),
                    CustomerLifecycleEvent.EventType.STATUS_CHANGED,
                    "Corporate customer status updated",
                    previousStatus,
                    savedCorporateCustomer.getStatus().name(),
                    "SYSTEM",
                    "Status update",
                    false,
                    false
                );
            }
            
            CorporateCustomerDTO responseDTO = mapToDTO(savedCorporateCustomer);
            return ApiResponse.success(responseDTO, "Corporate customer updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating corporate customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update corporate customer: " + e.getMessage());
        }
    }

    public ApiResponse<Void> deleteCorporateCustomer(UUID corporateCustomerId) {
        try {
            Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
            if (corporateCustomer.isEmpty() || corporateCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }

            CorporateCustomer existingCorporateCustomer = corporateCustomer.get();
            existingCorporateCustomer.setIsDeleted(true);
            existingCorporateCustomer.setStatus(CorporateCustomer.CorporateStatus.CLOSED);
            existingCorporateCustomer.setUpdatedAt(LocalDateTime.now());
            
            corporateCustomerRepository.save(existingCorporateCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                existingCorporateCustomer.getId(),
                CustomerLifecycleEvent.EventType.CLOSED,
                "Corporate customer account closed",
                existingCorporateCustomer.getStatus().name(),
                "CLOSED",
                "SYSTEM",
                "Account closure",
                false,
                false
            );
            
            return ApiResponse.success(null, "Corporate customer deleted successfully");
            
        } catch (Exception e) {
            log.error("Error deleting corporate customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to delete corporate customer: " + e.getMessage());
        }
    }

    public ApiResponse<Page<CorporateCustomerDTO>> getAllCorporateCustomers(Pageable pageable) {
        try {
            Page<CorporateCustomer> corporateCustomers = corporateCustomerRepository.findAll(pageable);
            Page<CorporateCustomerDTO> corporateCustomerDTOs = corporateCustomers.map(this::mapToDTO);
            return ApiResponse.success(corporateCustomerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate customers: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve corporate customers: " + e.getMessage());
        }
    }

    public ApiResponse<Page<CorporateCustomerDTO>> searchCorporateCustomers(String searchTerm, Pageable pageable) {
        try {
            Page<CorporateCustomer> corporateCustomers = corporateCustomerRepository.searchCustomers(searchTerm, pageable);
            Page<CorporateCustomerDTO> corporateCustomerDTOs = corporateCustomers.map(this::mapToDTO);
            return ApiResponse.success(corporateCustomerDTOs);
            
        } catch (Exception e) {
            log.error("Error searching corporate customers: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to search corporate customers: " + e.getMessage());
        }
    }

    public ApiResponse<List<CorporateCustomerDTO>> getCorporateCustomersByStatus(CorporateCustomer.CorporateStatus status) {
        try {
            List<CorporateCustomer> corporateCustomers = corporateCustomerRepository.findByStatus(status);
            List<CorporateCustomerDTO> corporateCustomerDTOs = corporateCustomers.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(corporateCustomerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate customers by status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve corporate customers: " + e.getMessage());
        }
    }

    public ApiResponse<List<CorporateCustomerDTO>> getCorporateCustomersByKycStatus(CorporateCustomer.KYCStatus kycStatus) {
        try {
            List<CorporateCustomer> corporateCustomers = corporateCustomerRepository.findByKycStatus(kycStatus);
            List<CorporateCustomerDTO> corporateCustomerDTOs = corporateCustomers.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(corporateCustomerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving corporate customers by KYC status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve corporate customers: " + e.getMessage());
        }
    }

    public ApiResponse<CorporateCustomerDTO> updateCorporateCustomerStatus(UUID corporateCustomerId, CorporateCustomer.CorporateStatus newStatus) {
        try {
            Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
            if (corporateCustomer.isEmpty() || corporateCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }

            CorporateCustomer existingCorporateCustomer = corporateCustomer.get();
            String previousStatus = existingCorporateCustomer.getStatus().name();
            existingCorporateCustomer.setStatus(newStatus);
            existingCorporateCustomer.setUpdatedAt(LocalDateTime.now());
            
            CorporateCustomer savedCorporateCustomer = corporateCustomerRepository.save(existingCorporateCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                savedCorporateCustomer.getId(),
                CustomerLifecycleEvent.EventType.STATUS_CHANGED,
                "Corporate customer status updated to " + newStatus.name(),
                previousStatus,
                newStatus.name(),
                "SYSTEM",
                "Status update",
                false,
                false
            );
            
            CorporateCustomerDTO responseDTO = mapToDTO(savedCorporateCustomer);
            return ApiResponse.success(responseDTO, "Corporate customer status updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating corporate customer status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update corporate customer status: " + e.getMessage());
        }
    }

    // Authorized Signatory Management
    public ApiResponse<AuthorizedSignatoryDTO> addAuthorizedSignatory(UUID corporateCustomerId, AuthorizedSignatoryDTO signatoryDTO) {
        try {
            Optional<CorporateCustomer> corporateCustomer = corporateCustomerRepository.findById(corporateCustomerId);
            if (corporateCustomer.isEmpty() || corporateCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Corporate customer not found", "CORPORATE_NOT_FOUND");
            }

            AuthorizedSignatory signatory = mapSignatoryToEntity(signatoryDTO);
            signatory.setCorporateCustomer(corporateCustomer.get());
            signatory.setStatus(AuthorizedSignatory.SignatoryStatus.ACTIVE);
            signatory.setKycStatus(AuthorizedSignatory.KYCStatus.PENDING);
            signatory.setCreatedAt(LocalDateTime.now());
            
            AuthorizedSignatory savedSignatory = authorizedSignatoryRepository.save(signatory);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                null,
                corporateCustomerId,
                CustomerLifecycleEvent.EventType.SIGNATORY_ADDED,
                "Authorized signatory added: " + savedSignatory.getFirstName() + " " + savedSignatory.getLastName(),
                null,
                savedSignatory.getStatus().name(),
                "SYSTEM",
                "Signatory addition",
                false,
                false
            );
            
            AuthorizedSignatoryDTO responseDTO = mapSignatoryToDTO(savedSignatory);
            return ApiResponse.success(responseDTO, "Authorized signatory added successfully");
            
        } catch (Exception e) {
            log.error("Error adding authorized signatory: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to add authorized signatory: " + e.getMessage());
        }
    }

    public ApiResponse<List<AuthorizedSignatoryDTO>> getAuthorizedSignatories(UUID corporateCustomerId) {
        try {
            List<AuthorizedSignatory> signatories = authorizedSignatoryRepository.findActiveByCorporateCustomerId(corporateCustomerId);
            List<AuthorizedSignatoryDTO> signatoryDTOs = signatories.stream()
                .map(this::mapSignatoryToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(signatoryDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving authorized signatories: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve authorized signatories: " + e.getMessage());
        }
    }

    // Helper methods
    private CorporateCustomer mapToEntity(CorporateCustomerDTO dto) {
        CorporateCustomer corporateCustomer = new CorporateCustomer();
        corporateCustomer.setCompanyName(dto.getCompanyName());
        corporateCustomer.setLegalName(dto.getLegalName());
        corporateCustomer.setRegistrationNumber(dto.getRegistrationNumber());
        corporateCustomer.setTaxId(dto.getTaxId());
        corporateCustomer.setBusinessType(dto.getBusinessType());
        corporateCustomer.setIndustry(dto.getIndustry());
        corporateCustomer.setCompanySize(dto.getCompanySize());
        corporateCustomer.setIncorporationDate(dto.getIncorporationDate());
        corporateCustomer.setBusinessAddress(dto.getBusinessAddress());
        corporateCustomer.setBusinessCity(dto.getBusinessCity());
        corporateCustomer.setBusinessState(dto.getBusinessState());
        corporateCustomer.setBusinessCountry(dto.getBusinessCountry());
        corporateCustomer.setBusinessPostalCode(dto.getBusinessPostalCode());
        corporateCustomer.setWebsite(dto.getWebsite());
        corporateCustomer.setAnnualRevenue(dto.getAnnualRevenue());
        corporateCustomer.setNumberOfEmployees(dto.getNumberOfEmployees());
        corporateCustomer.setBusinessDescription(dto.getBusinessDescription());
        corporateCustomer.setPreferredLanguage(dto.getPreferredLanguage());
        corporateCustomer.setMarketingConsent(dto.getMarketingConsent());
        corporateCustomer.setDataProcessingConsent(dto.getDataProcessingConsent());
        corporateCustomer.setLogoUrl(dto.getLogoUrl());
        corporateCustomer.setNotes(dto.getNotes());
        return corporateCustomer;
    }

    private CorporateCustomerDTO mapToDTO(CorporateCustomer corporateCustomer) {
        return CorporateCustomerDTO.builder()
            .id(corporateCustomer.getId().toString())
            .companyName(corporateCustomer.getCompanyName())
            .legalName(corporateCustomer.getLegalName())
            .registrationNumber(corporateCustomer.getRegistrationNumber())
            .taxId(corporateCustomer.getTaxId())
            .businessType(corporateCustomer.getBusinessType())
            .industry(corporateCustomer.getIndustry())
            .companySize(corporateCustomer.getCompanySize())
            .incorporationDate(corporateCustomer.getIncorporationDate())
            .businessAddress(corporateCustomer.getBusinessAddress())
            .businessCity(corporateCustomer.getBusinessCity())
            .businessState(corporateCustomer.getBusinessState())
            .businessCountry(corporateCustomer.getBusinessCountry())
            .businessPostalCode(corporateCustomer.getBusinessPostalCode())
            .website(corporateCustomer.getWebsite())
            .annualRevenue(corporateCustomer.getAnnualRevenue())
            .numberOfEmployees(corporateCustomer.getNumberOfEmployees())
            .businessDescription(corporateCustomer.getBusinessDescription())
            .status(corporateCustomer.getStatus().name())
            .kycStatus(corporateCustomer.getKycStatus().name())
            .kycVerifiedAt(corporateCustomer.getKycVerifiedAt())
            .kycVerifiedBy(corporateCustomer.getKycVerifiedBy())
            .riskRating(corporateCustomer.getRiskRating())
            .complianceTier(corporateCustomer.getComplianceTier())
            .preferredLanguage(corporateCustomer.getPreferredLanguage())
            .marketingConsent(corporateCustomer.getMarketingConsent())
            .dataProcessingConsent(corporateCustomer.getDataProcessingConsent())
            .lastLoginAt(corporateCustomer.getLastLoginAt())
            .logoUrl(corporateCustomer.getLogoUrl())
            .notes(corporateCustomer.getNotes())
            .createdAt(corporateCustomer.getCreatedAt())
            .updatedAt(corporateCustomer.getUpdatedAt())
            .build();
    }

    private AuthorizedSignatory mapSignatoryToEntity(AuthorizedSignatoryDTO dto) {
        AuthorizedSignatory signatory = new AuthorizedSignatory();
        signatory.setFirstName(dto.getFirstName());
        signatory.setLastName(dto.getLastName());
        signatory.setEmail(dto.getEmail());
        signatory.setPhoneNumber(dto.getPhoneNumber());
        signatory.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null) {
            signatory.setGender(AuthorizedSignatory.Gender.valueOf(dto.getGender()));
        }
        signatory.setPosition(dto.getPosition());
        signatory.setAuthorityLevel(dto.getAuthorityLevel());
        signatory.setSigningLimit(dto.getSigningLimit());
        signatory.setAddress(dto.getAddress());
        signatory.setCity(dto.getCity());
        signatory.setState(dto.getState());
        signatory.setCountry(dto.getCountry());
        signatory.setPostalCode(dto.getPostalCode());
        signatory.setIdDocumentType(dto.getIdDocumentType());
        signatory.setIdDocumentNumber(dto.getIdDocumentNumber());
        signatory.setIdDocumentExpiry(dto.getIdDocumentExpiry());
        signatory.setProfileImageUrl(dto.getProfileImageUrl());
        signatory.setNotes(dto.getNotes());
        return signatory;
    }

    private AuthorizedSignatoryDTO mapSignatoryToDTO(AuthorizedSignatory signatory) {
        return AuthorizedSignatoryDTO.builder()
            .id(signatory.getId().toString())
            .corporateCustomerId(signatory.getCorporateCustomer().getId().toString())
            .firstName(signatory.getFirstName())
            .lastName(signatory.getLastName())
            .email(signatory.getEmail())
            .phoneNumber(signatory.getPhoneNumber())
            .dateOfBirth(signatory.getDateOfBirth())
            .gender(signatory.getGender() != null ? signatory.getGender().name() : null)
            .position(signatory.getPosition())
            .authorityLevel(signatory.getAuthorityLevel())
            .signingLimit(signatory.getSigningLimit())
            .address(signatory.getAddress())
            .city(signatory.getCity())
            .state(signatory.getState())
            .country(signatory.getCountry())
            .postalCode(signatory.getPostalCode())
            .status(signatory.getStatus().name())
            .kycStatus(signatory.getKycStatus().name())
            .kycVerifiedAt(signatory.getKycVerifiedAt())
            .kycVerifiedBy(signatory.getKycVerifiedBy())
            .idDocumentType(signatory.getIdDocumentType())
            .idDocumentNumber(signatory.getIdDocumentNumber())
            .idDocumentExpiry(signatory.getIdDocumentExpiry())
            .profileImageUrl(signatory.getProfileImageUrl())
            .notes(signatory.getNotes())
            .createdAt(signatory.getCreatedAt())
            .updatedAt(signatory.getUpdatedAt())
            .build();
    }

    private void updateCorporateCustomerFields(CorporateCustomer corporateCustomer, CorporateCustomerDTO dto) {
        if (dto.getCompanyName() != null) corporateCustomer.setCompanyName(dto.getCompanyName());
        if (dto.getLegalName() != null) corporateCustomer.setLegalName(dto.getLegalName());
        if (dto.getBusinessType() != null) corporateCustomer.setBusinessType(dto.getBusinessType());
        if (dto.getIndustry() != null) corporateCustomer.setIndustry(dto.getIndustry());
        if (dto.getCompanySize() != null) corporateCustomer.setCompanySize(dto.getCompanySize());
        if (dto.getIncorporationDate() != null) corporateCustomer.setIncorporationDate(dto.getIncorporationDate());
        if (dto.getBusinessAddress() != null) corporateCustomer.setBusinessAddress(dto.getBusinessAddress());
        if (dto.getBusinessCity() != null) corporateCustomer.setBusinessCity(dto.getBusinessCity());
        if (dto.getBusinessState() != null) corporateCustomer.setBusinessState(dto.getBusinessState());
        if (dto.getBusinessCountry() != null) corporateCustomer.setBusinessCountry(dto.getBusinessCountry());
        if (dto.getBusinessPostalCode() != null) corporateCustomer.setBusinessPostalCode(dto.getBusinessPostalCode());
        if (dto.getWebsite() != null) corporateCustomer.setWebsite(dto.getWebsite());
        if (dto.getAnnualRevenue() != null) corporateCustomer.setAnnualRevenue(dto.getAnnualRevenue());
        if (dto.getNumberOfEmployees() != null) corporateCustomer.setNumberOfEmployees(dto.getNumberOfEmployees());
        if (dto.getBusinessDescription() != null) corporateCustomer.setBusinessDescription(dto.getBusinessDescription());
        if (dto.getPreferredLanguage() != null) corporateCustomer.setPreferredLanguage(dto.getPreferredLanguage());
        if (dto.getMarketingConsent() != null) corporateCustomer.setMarketingConsent(dto.getMarketingConsent());
        if (dto.getDataProcessingConsent() != null) corporateCustomer.setDataProcessingConsent(dto.getDataProcessingConsent());
        if (dto.getLogoUrl() != null) corporateCustomer.setLogoUrl(dto.getLogoUrl());
        if (dto.getNotes() != null) corporateCustomer.setNotes(dto.getNotes());
    }
}
