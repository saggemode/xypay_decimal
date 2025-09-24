package com.xypay.customer.repository;

import com.xypay.common.entity.CorporateCustomer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CorporateCustomerRepository extends JpaRepository<CorporateCustomer, UUID> {
    
    // Basic queries
    Optional<CorporateCustomer> findByRegistrationNumber(String registrationNumber);
    Optional<CorporateCustomer> findByTaxId(String taxId);
    List<CorporateCustomer> findByStatus(CorporateCustomer.CorporateStatus status);
    List<CorporateCustomer> findByKycStatus(CorporateCustomer.KYCStatus kycStatus);
    List<CorporateCustomer> findByBusinessType(String businessType);
    List<CorporateCustomer> findByIndustry(String industry);
    List<CorporateCustomer> findByCompanySize(String companySize);
    
    // Advanced queries
    @Query("SELECT c FROM CorporateCustomer c WHERE c.registrationNumber = :registrationNumber AND c.isDeleted = false")
    Optional<CorporateCustomer> findActiveByRegistrationNumber(@Param("registrationNumber") String registrationNumber);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.taxId = :taxId AND c.isDeleted = false")
    Optional<CorporateCustomer> findActiveByTaxId(@Param("taxId") String taxId);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.status = :status AND c.isDeleted = false")
    Page<CorporateCustomer> findActiveByStatus(@Param("status") CorporateCustomer.CorporateStatus status, Pageable pageable);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.kycStatus = :kycStatus AND c.isDeleted = false")
    Page<CorporateCustomer> findActiveByKycStatus(@Param("kycStatus") CorporateCustomer.KYCStatus kycStatus, Pageable pageable);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.riskRating = :riskRating AND c.isDeleted = false")
    List<CorporateCustomer> findByRiskRating(@Param("riskRating") String riskRating);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.complianceTier = :complianceTier AND c.isDeleted = false")
    List<CorporateCustomer> findByComplianceTier(@Param("complianceTier") String complianceTier);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.lastLoginAt < :date AND c.isDeleted = false")
    List<CorporateCustomer> findInactiveCustomers(@Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.createdAt BETWEEN :startDate AND :endDate AND c.isDeleted = false")
    Page<CorporateCustomer> findCustomersByRegistrationDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
    
    @Query("SELECT c FROM CorporateCustomer c WHERE " +
           "LOWER(c.companyName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.legalName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.registrationNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.taxId) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND c.isDeleted = false")
    Page<CorporateCustomer> searchCustomers(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT COUNT(c) FROM CorporateCustomer c WHERE c.status = :status AND c.isDeleted = false")
    Long countByStatus(@Param("status") CorporateCustomer.CorporateStatus status);
    
    @Query("SELECT COUNT(c) FROM CorporateCustomer c WHERE c.kycStatus = :kycStatus AND c.isDeleted = false")
    Long countByKycStatus(@Param("kycStatus") CorporateCustomer.KYCStatus kycStatus);
    
    @Query("SELECT COUNT(c) FROM CorporateCustomer c WHERE c.businessType = :businessType AND c.isDeleted = false")
    Long countByBusinessType(@Param("businessType") String businessType);
    
    @Query("SELECT COUNT(c) FROM CorporateCustomer c WHERE c.industry = :industry AND c.isDeleted = false")
    Long countByIndustry(@Param("industry") String industry);
    
    // Compliance queries
    @Query("SELECT c FROM CorporateCustomer c WHERE c.kycStatus = 'PENDING' AND c.createdAt < :date AND c.isDeleted = false")
    List<CorporateCustomer> findPendingKycOlderThan(@Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.riskRating IN :riskRatings AND c.isDeleted = false")
    List<CorporateCustomer> findByRiskRatings(@Param("riskRatings") List<String> riskRatings);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.annualRevenue >= :minRevenue AND c.isDeleted = false")
    List<CorporateCustomer> findByMinAnnualRevenue(@Param("minRevenue") Double minRevenue);
    
    @Query("SELECT c FROM CorporateCustomer c WHERE c.numberOfEmployees >= :minEmployees AND c.isDeleted = false")
    List<CorporateCustomer> findByMinEmployees(@Param("minEmployees") Integer minEmployees);
}
