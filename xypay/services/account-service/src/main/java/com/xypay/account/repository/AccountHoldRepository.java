package com.xypay.account.repository;

import com.xypay.common.entity.AccountHold;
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
public interface AccountHoldRepository extends JpaRepository<AccountHold, UUID> {
    
    // Basic queries
    Optional<AccountHold> findByHoldReference(String holdReference);
    List<AccountHold> findByAccountId(UUID accountId);
    List<AccountHold> findByHoldType(AccountHold.HoldType holdType);
    List<AccountHold> findByStatus(AccountHold.HoldStatus status);
    
    // Advanced queries
    @Query("SELECT h FROM AccountHold h WHERE h.holdReference = :holdReference AND h.isDeleted = false")
    Optional<AccountHold> findActiveByHoldReference(@Param("holdReference") String holdReference);
    
    @Query("SELECT h FROM AccountHold h WHERE h.account.id = :accountId AND h.isDeleted = false")
    List<AccountHold> findActiveByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT h FROM AccountHold h WHERE h.account.id = :accountId AND h.status = :status AND h.isDeleted = false")
    List<AccountHold> findActiveByAccountIdAndStatus(@Param("accountId") UUID accountId, @Param("status") AccountHold.HoldStatus status);
    
    @Query("SELECT h FROM AccountHold h WHERE h.holdType = :holdType AND h.isDeleted = false")
    List<AccountHold> findActiveByHoldType(@Param("holdType") AccountHold.HoldType holdType);
    
    @Query("SELECT h FROM AccountHold h WHERE h.status = :status AND h.isDeleted = false")
    Page<AccountHold> findActiveByStatus(@Param("status") AccountHold.HoldStatus status, Pageable pageable);
    
    @Query("SELECT h FROM AccountHold h WHERE h.expiryDate < :date AND h.status = 'ACTIVE' AND h.isDeleted = false")
    List<AccountHold> findExpiredHolds(@Param("date") LocalDateTime date);
    
    @Query("SELECT h FROM AccountHold h WHERE h.expiryDate BETWEEN :startDate AND :endDate AND h.isDeleted = false")
    List<AccountHold> findHoldsExpiringBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT h FROM AccountHold h WHERE h.isAutomaticRelease = true AND h.status = 'ACTIVE' AND h.isDeleted = false")
    List<AccountHold> findHoldsForAutomaticRelease();
    
    @Query("SELECT h FROM AccountHold h WHERE h.transactionReference = :transactionReference AND h.isDeleted = false")
    List<AccountHold> findByTransactionReference(@Param("transactionReference") String transactionReference);
    
    @Query("SELECT h FROM AccountHold h WHERE h.externalReference = :externalReference AND h.isDeleted = false")
    List<AccountHold> findByExternalReference(@Param("externalReference") String externalReference);
    
    @Query("SELECT h FROM AccountHold h WHERE h.relatedHoldId = :relatedHoldId AND h.isDeleted = false")
    List<AccountHold> findByRelatedHoldId(@Param("relatedHoldId") String relatedHoldId);
    
    @Query("SELECT h FROM AccountHold h WHERE h.priority = :priority AND h.isDeleted = false")
    List<AccountHold> findByPriority(@Param("priority") String priority);
    
    @Query("SELECT h FROM AccountHold h WHERE h.placedDate BETWEEN :startDate AND :endDate AND h.isDeleted = false")
    List<AccountHold> findHoldsPlacedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT h FROM AccountHold h WHERE h.releasedDate BETWEEN :startDate AND :endDate AND h.isDeleted = false")
    List<AccountHold> findHoldsReleasedBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(h) FROM AccountHold h WHERE h.account.id = :accountId AND h.isDeleted = false")
    Long countByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT COUNT(h) FROM AccountHold h WHERE h.account.id = :accountId AND h.status = :status AND h.isDeleted = false")
    Long countByAccountIdAndStatus(@Param("accountId") UUID accountId, @Param("status") AccountHold.HoldStatus status);
    
    @Query("SELECT COUNT(h) FROM AccountHold h WHERE h.holdType = :holdType AND h.isDeleted = false")
    Long countByHoldType(@Param("holdType") AccountHold.HoldType holdType);
    
    @Query("SELECT COUNT(h) FROM AccountHold h WHERE h.status = :status AND h.isDeleted = false")
    Long countByStatus(@Param("status") AccountHold.HoldStatus status);
    
    // Analytics queries
    @Query("SELECT h.holdType, COUNT(h) FROM AccountHold h WHERE h.isDeleted = false GROUP BY h.holdType")
    List<Object[]> countHoldsByType();
    
    @Query("SELECT h.status, COUNT(h) FROM AccountHold h WHERE h.isDeleted = false GROUP BY h.status")
    List<Object[]> countHoldsByStatus();
    
    @Query("SELECT h.priority, COUNT(h) FROM AccountHold h WHERE h.isDeleted = false GROUP BY h.priority")
    List<Object[]> countHoldsByPriority();
    
    @Query("SELECT SUM(h.holdAmount) FROM AccountHold h WHERE h.account.id = :accountId AND h.status = 'ACTIVE' AND h.isDeleted = false")
    String getTotalActiveHoldsForAccount(@Param("accountId") UUID accountId);

    // Additional methods required by service
    @Query("SELECT h FROM AccountHold h WHERE h.expiryDate < :date AND h.status = 'ACTIVE' AND h.isDeleted = false")
    List<AccountHold> findExpiredHolds();

    @Query("SELECT h FROM AccountHold h WHERE h.expiryDate BETWEEN :now AND :futureDate AND h.status = 'ACTIVE' AND h.isDeleted = false")
    List<AccountHold> findExpiringHolds(@Param("now") LocalDateTime now, @Param("futureDate") LocalDateTime futureDate);

    @Query("SELECT h FROM AccountHold h WHERE h.account.id = :accountId AND h.holdReference = :holdReference AND h.isDeleted = false")
    Optional<AccountHold> findByAccountIdAndHoldReference(@Param("accountId") UUID accountId, @Param("holdReference") String holdReference);
}
