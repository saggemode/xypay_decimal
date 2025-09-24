package com.xypay.customer.repository;

import com.xypay.common.entity.KYCDocument;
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
public interface KYCDocumentRepository extends JpaRepository<KYCDocument, UUID> {
    
    // Basic queries
    List<KYCDocument> findByCustomerId(UUID customerId);
    List<KYCDocument> findByCorporateCustomerId(UUID corporateCustomerId);
    List<KYCDocument> findByAuthorizedSignatoryId(UUID authorizedSignatoryId);
    List<KYCDocument> findByDocumentType(KYCDocument.DocumentType documentType);
    List<KYCDocument> findByVerificationStatus(KYCDocument.VerificationStatus verificationStatus);
    
    // Advanced queries
    @Query("SELECT d FROM KYCDocument d WHERE d.customer.id = :customerId AND d.isDeleted = false")
    List<KYCDocument> findActiveByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.corporateCustomer.id = :corporateCustomerId AND d.isDeleted = false")
    List<KYCDocument> findActiveByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.authorizedSignatory.id = :authorizedSignatoryId AND d.isDeleted = false")
    List<KYCDocument> findActiveByAuthorizedSignatoryId(@Param("authorizedSignatoryId") UUID authorizedSignatoryId);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.verificationStatus = :verificationStatus AND d.isDeleted = false")
    Page<KYCDocument> findActiveByVerificationStatus(@Param("verificationStatus") KYCDocument.VerificationStatus verificationStatus, Pageable pageable);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.documentType = :documentType AND d.isDeleted = false")
    List<KYCDocument> findActiveByDocumentType(@Param("documentType") KYCDocument.DocumentType documentType);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.expiryDate < :date AND d.isDeleted = false")
    List<KYCDocument> findExpiredDocuments(@Param("date") LocalDateTime date);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.expiryDate BETWEEN :startDate AND :endDate AND d.isDeleted = false")
    List<KYCDocument> findDocumentsExpiringBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.verifiedAt BETWEEN :startDate AND :endDate AND d.isDeleted = false")
    List<KYCDocument> findDocumentsVerifiedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.confidenceScore < :minScore AND d.isDeleted = false")
    List<KYCDocument> findDocumentsWithLowConfidence(@Param("minScore") Double minScore);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.customer.id = :customerId AND d.documentType = :documentType AND d.isDeleted = false")
    Optional<KYCDocument> findActiveByCustomerIdAndDocumentType(@Param("customerId") UUID customerId, @Param("documentType") KYCDocument.DocumentType documentType);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.corporateCustomer.id = :corporateCustomerId AND d.documentType = :documentType AND d.isDeleted = false")
    Optional<KYCDocument> findActiveByCorporateCustomerIdAndDocumentType(@Param("corporateCustomerId") UUID corporateCustomerId, @Param("documentType") KYCDocument.DocumentType documentType);
    
    @Query("SELECT COUNT(d) FROM KYCDocument d WHERE d.customer.id = :customerId AND d.isDeleted = false")
    Long countByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT COUNT(d) FROM KYCDocument d WHERE d.corporateCustomer.id = :corporateCustomerId AND d.isDeleted = false")
    Long countByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT COUNT(d) FROM KYCDocument d WHERE d.verificationStatus = :verificationStatus AND d.isDeleted = false")
    Long countByVerificationStatus(@Param("verificationStatus") KYCDocument.VerificationStatus verificationStatus);
    
    @Query("SELECT COUNT(d) FROM KYCDocument d WHERE d.documentType = :documentType AND d.isDeleted = false")
    Long countByDocumentType(@Param("documentType") KYCDocument.DocumentType documentType);
    
    // Compliance queries
    @Query("SELECT d FROM KYCDocument d WHERE d.verificationStatus = 'PENDING' AND d.createdAt < :date AND d.isDeleted = false")
    List<KYCDocument> findPendingDocumentsOlderThan(@Param("date") LocalDateTime date);
    
    @Query("SELECT d FROM KYCDocument d WHERE d.verificationStatus = 'REQUIRES_MANUAL_REVIEW' AND d.isDeleted = false")
    List<KYCDocument> findDocumentsRequiringManualReview();
    
    @Query("SELECT d FROM KYCDocument d WHERE d.verifiedBy = :verifiedBy AND d.isDeleted = false")
    List<KYCDocument> findDocumentsVerifiedBy(@Param("verifiedBy") String verifiedBy);
}
