package com.xypay.account.repository;

import com.xypay.common.entity.AccountLimit;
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
public interface AccountLimitRepository extends JpaRepository<AccountLimit, UUID> {
    
    // Basic queries
    List<AccountLimit> findByAccountId(UUID accountId);
    List<AccountLimit> findByLimitType(AccountLimit.LimitType limitType);
    List<AccountLimit> findByStatus(AccountLimit.LimitStatus status);
    
    // Advanced queries
    @Query("SELECT l FROM AccountLimit l WHERE l.account.id = :accountId AND l.isDeleted = false")
    List<AccountLimit> findActiveByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.account.id = :accountId AND l.limitType = :limitType AND l.isDeleted = false")
    Optional<AccountLimit> findActiveByAccountIdAndLimitType(@Param("accountId") UUID accountId, @Param("limitType") AccountLimit.LimitType limitType);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.limitType = :limitType AND l.isDeleted = false")
    List<AccountLimit> findActiveByLimitType(@Param("limitType") AccountLimit.LimitType limitType);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.status = :status AND l.isDeleted = false")
    Page<AccountLimit> findActiveByStatus(@Param("status") AccountLimit.LimitStatus status, Pageable pageable);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.autoResetEnabled = :enabled AND l.isDeleted = false")
    List<AccountLimit> findByAutoResetEnabled(@Param("enabled") Boolean enabled);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.nextResetDate < :date AND l.isDeleted = false")
    List<AccountLimit> findLimitsDueForReset(@Param("date") LocalDateTime date);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.expiryDate < :date AND l.isDeleted = false")
    List<AccountLimit> findExpiredLimits(@Param("date") LocalDateTime date);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.expiryDate BETWEEN :startDate AND :endDate AND l.isDeleted = false")
    List<AccountLimit> findLimitsExpiringBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.usedAmount >= l.limitAmount AND l.isDeleted = false")
    List<AccountLimit> findExceededLimits();
    
    @Query("SELECT l FROM AccountLimit l WHERE l.alertSent = false AND l.usedAmount >= (l.limitAmount * l.alertThresholdPercentage / 100) AND l.isDeleted = false")
    List<AccountLimit> findLimitsRequiringAlert();
    
    @Query("SELECT l FROM AccountLimit l WHERE l.resetFrequency = :frequency AND l.isDeleted = false")
    List<AccountLimit> findByResetFrequency(@Param("frequency") String frequency);
    
    @Query("SELECT l FROM AccountLimit l WHERE l.effectiveDate <= :date AND (l.expiryDate IS NULL OR l.expiryDate > :date) AND l.isDeleted = false")
    List<AccountLimit> findActiveLimitsOnDate(@Param("date") LocalDateTime date);
    
    @Query("SELECT COUNT(l) FROM AccountLimit l WHERE l.account.id = :accountId AND l.isDeleted = false")
    Long countByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT COUNT(l) FROM AccountLimit l WHERE l.limitType = :limitType AND l.isDeleted = false")
    Long countByLimitType(@Param("limitType") AccountLimit.LimitType limitType);
    
    @Query("SELECT COUNT(l) FROM AccountLimit l WHERE l.status = :status AND l.isDeleted = false")
    Long countByStatus(@Param("status") AccountLimit.LimitStatus status);
    
    // Analytics queries
    @Query("SELECT l.limitType, COUNT(l) FROM AccountLimit l WHERE l.isDeleted = false GROUP BY l.limitType")
    List<Object[]> countLimitsByType();
    
    @Query("SELECT l.status, COUNT(l) FROM AccountLimit l WHERE l.isDeleted = false GROUP BY l.status")
    List<Object[]> countLimitsByStatus();
    
    @Query("SELECT l.resetFrequency, COUNT(l) FROM AccountLimit l WHERE l.isDeleted = false GROUP BY l.resetFrequency")
    List<Object[]> countLimitsByResetFrequency();
}
