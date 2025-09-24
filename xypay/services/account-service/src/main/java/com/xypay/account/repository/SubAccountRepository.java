package com.xypay.account.repository;

import com.xypay.common.entity.SubAccount;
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
public interface SubAccountRepository extends JpaRepository<SubAccount, UUID> {
    
    // Basic queries
    Optional<SubAccount> findBySubAccountNumber(String subAccountNumber);
    List<SubAccount> findByParentAccountId(UUID parentAccountId);
    List<SubAccount> findByCustomerId(String customerId);
    List<SubAccount> findBySubAccountType(SubAccount.SubAccountType subAccountType);
    List<SubAccount> findByStatus(SubAccount.SubAccountStatus status);
    
    // Advanced queries
    @Query("SELECT s FROM SubAccount s WHERE s.subAccountNumber = :subAccountNumber AND s.isDeleted = false")
    Optional<SubAccount> findActiveBySubAccountNumber(@Param("subAccountNumber") String subAccountNumber);
    
    @Query("SELECT s FROM SubAccount s WHERE s.parentAccount.id = :parentAccountId AND s.isDeleted = false")
    List<SubAccount> findActiveByParentAccountId(@Param("parentAccountId") UUID parentAccountId);
    
    @Query("SELECT s FROM SubAccount s WHERE s.customerId = :customerId AND s.isDeleted = false")
    List<SubAccount> findActiveByCustomerId(@Param("customerId") String customerId);
    
    @Query("SELECT s FROM SubAccount s WHERE s.status = :status AND s.isDeleted = false")
    Page<SubAccount> findActiveByStatus(@Param("status") SubAccount.SubAccountStatus status, Pageable pageable);
    
    @Query("SELECT s FROM SubAccount s WHERE s.subAccountType = :subAccountType AND s.isDeleted = false")
    List<SubAccount> findActiveBySubAccountType(@Param("subAccountType") SubAccount.SubAccountType subAccountType);
    
    @Query("SELECT s FROM SubAccount s WHERE s.isVirtual = :isVirtual AND s.isDeleted = false")
    List<SubAccount> findByVirtualStatus(@Param("isVirtual") Boolean isVirtual);
    
    @Query("SELECT s FROM SubAccount s WHERE s.autoTransferEnabled = :enabled AND s.isDeleted = false")
    List<SubAccount> findByAutoTransferEnabled(@Param("enabled") Boolean enabled);
    
    @Query("SELECT s FROM SubAccount s WHERE s.expiryDate < :date AND s.isDeleted = false")
    List<SubAccount> findExpiredSubAccounts(@Param("date") LocalDateTime date);
    
    @Query("SELECT s FROM SubAccount s WHERE s.expiryDate BETWEEN :startDate AND :endDate AND s.isDeleted = false")
    List<SubAccount> findSubAccountsExpiringBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT s FROM SubAccount s WHERE s.lastActivityDate < :date AND s.isDeleted = false")
    List<SubAccount> findInactiveSubAccounts(@Param("date") LocalDateTime date);
    
    @Query("SELECT s FROM SubAccount s WHERE s.purpose = :purpose AND s.isDeleted = false")
    List<SubAccount> findByPurpose(@Param("purpose") String purpose);
    
    @Query("SELECT s FROM SubAccount s WHERE s.parentAccount.id = :parentAccountId AND s.subAccountType = :subAccountType AND s.isDeleted = false")
    List<SubAccount> findActiveByParentAccountIdAndType(@Param("parentAccountId") UUID parentAccountId, @Param("subAccountType") SubAccount.SubAccountType subAccountType);
    
    @Query("SELECT COUNT(s) FROM SubAccount s WHERE s.parentAccount.id = :parentAccountId AND s.isDeleted = false")
    Long countByParentAccountId(@Param("parentAccountId") UUID parentAccountId);
    
    @Query("SELECT COUNT(s) FROM SubAccount s WHERE s.customerId = :customerId AND s.isDeleted = false")
    Long countByCustomerId(@Param("customerId") String customerId);
    
    @Query("SELECT COUNT(s) FROM SubAccount s WHERE s.status = :status AND s.isDeleted = false")
    Long countByStatus(@Param("status") SubAccount.SubAccountStatus status);
    
    @Query("SELECT COUNT(s) FROM SubAccount s WHERE s.subAccountType = :subAccountType AND s.isDeleted = false")
    Long countBySubAccountType(@Param("subAccountType") SubAccount.SubAccountType subAccountType);
    
    // Analytics queries
    @Query("SELECT s.subAccountType, COUNT(s) FROM SubAccount s WHERE s.isDeleted = false GROUP BY s.subAccountType")
    List<Object[]> countSubAccountsByType();
    
    @Query("SELECT s.status, COUNT(s) FROM SubAccount s WHERE s.isDeleted = false GROUP BY s.status")
    List<Object[]> countSubAccountsByStatus();
    
    @Query("SELECT s.isVirtual, COUNT(s) FROM SubAccount s WHERE s.isDeleted = false GROUP BY s.isVirtual")
    List<Object[]> countSubAccountsByVirtualStatus();
}
