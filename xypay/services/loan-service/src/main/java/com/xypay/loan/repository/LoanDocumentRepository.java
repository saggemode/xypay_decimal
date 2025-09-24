package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LoanDocumentRepository extends JpaRepository<LoanDocument, UUID> {

    List<LoanDocument> findByLoanApplicationIdOrderByCreatedAtAsc(UUID loanApplicationId);

    List<LoanDocument> findByLoanApplicationIdAndDocumentType(UUID loanApplicationId, String documentType);

    List<LoanDocument> findByLoanApplicationIdAndDocumentStatus(UUID loanApplicationId, String documentStatus);

    List<LoanDocument> findByLoanApplicationIdAndVerificationStatus(UUID loanApplicationId, String verificationStatus);

    @Query("SELECT d FROM LoanDocument d WHERE d.loanApplicationId = :applicationId AND d.isRequired = true AND d.verificationStatus != 'VERIFIED'")
    List<LoanDocument> findRequiredUnverifiedDocuments(@Param("applicationId") UUID applicationId);

    @Query("SELECT d FROM LoanDocument d WHERE d.loanApplicationId = :applicationId AND d.documentStatus = 'EXPIRED'")
    List<LoanDocument> findExpiredDocuments(@Param("applicationId") UUID applicationId);

    @Query("SELECT d FROM LoanDocument d WHERE d.verifiedBy = :verifiedBy AND d.verificationStatus = 'VERIFIED'")
    List<LoanDocument> findVerifiedDocumentsByUser(@Param("verifiedBy") String verifiedBy);

    @Query("SELECT COUNT(d) FROM LoanDocument d WHERE d.loanApplicationId = :applicationId AND d.isRequired = true")
    Long countRequiredDocumentsByApplicationId(@Param("applicationId") UUID applicationId);

    @Query("SELECT COUNT(d) FROM LoanDocument d WHERE d.loanApplicationId = :applicationId AND d.isRequired = true AND d.verificationStatus = 'VERIFIED'")
    Long countVerifiedRequiredDocumentsByApplicationId(@Param("applicationId") UUID applicationId);

    @Query("SELECT d.documentType, COUNT(d) FROM LoanDocument d WHERE d.loanApplicationId = :applicationId GROUP BY d.documentType")
    List<Object[]> countDocumentsByTypeAndApplicationId(@Param("applicationId") UUID applicationId);
}
