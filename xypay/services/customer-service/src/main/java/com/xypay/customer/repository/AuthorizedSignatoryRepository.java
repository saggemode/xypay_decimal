package com.xypay.customer.repository;

import com.xypay.common.entity.AuthorizedSignatory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthorizedSignatoryRepository extends JpaRepository<AuthorizedSignatory, UUID> {
    
    // Basic queries
    List<AuthorizedSignatory> findByCorporateCustomerId(UUID corporateCustomerId);
    List<AuthorizedSignatory> findByStatus(AuthorizedSignatory.SignatoryStatus status);
    List<AuthorizedSignatory> findByKycStatus(AuthorizedSignatory.KYCStatus kycStatus);
    List<AuthorizedSignatory> findByAuthorityLevel(String authorityLevel);
    List<AuthorizedSignatory> findByPosition(String position);
    
    // Advanced queries
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.isDeleted = false")
    List<AuthorizedSignatory> findActiveByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.status = :status AND s.isDeleted = false")
    List<AuthorizedSignatory> findActiveByCorporateCustomerIdAndStatus(
        @Param("corporateCustomerId") UUID corporateCustomerId, 
        @Param("status") AuthorizedSignatory.SignatoryStatus status
    );
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.authorityLevel = :authorityLevel AND s.isDeleted = false")
    List<AuthorizedSignatory> findActiveByCorporateCustomerIdAndAuthorityLevel(
        @Param("corporateCustomerId") UUID corporateCustomerId, 
        @Param("authorityLevel") String authorityLevel
    );
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.email = :email AND s.isDeleted = false")
    Optional<AuthorizedSignatory> findActiveByEmail(@Param("email") String email);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.phoneNumber = :phoneNumber AND s.isDeleted = false")
    Optional<AuthorizedSignatory> findActiveByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.kycStatus = :kycStatus AND s.isDeleted = false")
    Page<AuthorizedSignatory> findActiveByKycStatus(@Param("kycStatus") AuthorizedSignatory.KYCStatus kycStatus, Pageable pageable);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE " +
           "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(s.position) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND s.isDeleted = false")
    Page<AuthorizedSignatory> searchSignatories(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT COUNT(s) FROM AuthorizedSignatory s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.isDeleted = false")
    Long countByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT COUNT(s) FROM AuthorizedSignatory s WHERE s.status = :status AND s.isDeleted = false")
    Long countByStatus(@Param("status") AuthorizedSignatory.SignatoryStatus status);
    
    @Query("SELECT COUNT(s) FROM AuthorizedSignatory s WHERE s.kycStatus = :kycStatus AND s.isDeleted = false")
    Long countByKycStatus(@Param("kycStatus") AuthorizedSignatory.KYCStatus kycStatus);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.authorityLevel = 'PRIMARY' AND s.isDeleted = false")
    Optional<AuthorizedSignatory> findPrimarySignatory(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT s FROM AuthorizedSignatory s WHERE s.signingLimit >= :minLimit AND s.isDeleted = false")
    List<AuthorizedSignatory> findByMinSigningLimit(@Param("minLimit") Double minLimit);
}
