package com.xypay.account.repository;

import com.xypay.common.entity.AccountLifecycleEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AccountLifecycleEventRepository extends JpaRepository<AccountLifecycleEvent, UUID> {
    
    // Basic queries
    List<AccountLifecycleEvent> findByAccountId(UUID accountId);
    List<AccountLifecycleEvent> findBySubAccountId(UUID subAccountId);
    List<AccountLifecycleEvent> findByEventType(AccountLifecycleEvent.EventType eventType);
    List<AccountLifecycleEvent> findByTriggeredBy(String triggeredBy);
    
    // Advanced queries
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.account.id = :accountId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByAccountIdOrderByTimestamp(@Param("accountId") UUID accountId);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.subAccount.id = :subAccountId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveBySubAccountIdOrderByTimestamp(@Param("subAccountId") UUID subAccountId);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<AccountLifecycleEvent> findActiveByEventType(@Param("eventType") AccountLifecycleEvent.EventType eventType, Pageable pageable);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<AccountLifecycleEvent> findActiveByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.isAutomated = :isAutomated AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<AccountLifecycleEvent> findActiveByAutomationStatus(@Param("isAutomated") Boolean isAutomated, Pageable pageable);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.requiresApproval = :requiresApproval AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<AccountLifecycleEvent> findActiveByApprovalRequired(@Param("requiresApproval") Boolean requiresApproval, Pageable pageable);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.triggeredBy = :triggeredBy AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<AccountLifecycleEvent> findActiveByTriggeredBy(@Param("triggeredBy") String triggeredBy, Pageable pageable);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.channel = :channel AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByChannel(@Param("channel") String channel);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.branchCode = :branchCode AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByBranchCode(@Param("branchCode") String branchCode);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.relatedTransactionId = :transactionId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByTransactionId(@Param("transactionId") String transactionId);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.relatedCustomerId = :customerId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByCustomerId(@Param("customerId") String customerId);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.account.id = :accountId AND e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveByAccountIdAndEventType(@Param("accountId") UUID accountId, @Param("eventType") AccountLifecycleEvent.EventType eventType);
    
    @Query("SELECT e FROM AccountLifecycleEvent e WHERE e.subAccount.id = :subAccountId AND e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<AccountLifecycleEvent> findActiveBySubAccountIdAndEventType(@Param("subAccountId") UUID subAccountId, @Param("eventType") AccountLifecycleEvent.EventType eventType);
    
    @Query("SELECT COUNT(e) FROM AccountLifecycleEvent e WHERE e.account.id = :accountId AND e.isDeleted = false")
    Long countByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT COUNT(e) FROM AccountLifecycleEvent e WHERE e.subAccount.id = :subAccountId AND e.isDeleted = false")
    Long countBySubAccountId(@Param("subAccountId") UUID subAccountId);
    
    @Query("SELECT COUNT(e) FROM AccountLifecycleEvent e WHERE e.eventType = :eventType AND e.isDeleted = false")
    Long countByEventType(@Param("eventType") AccountLifecycleEvent.EventType eventType);
    
    @Query("SELECT COUNT(e) FROM AccountLifecycleEvent e WHERE e.isAutomated = :isAutomated AND e.isDeleted = false")
    Long countByAutomationStatus(@Param("isAutomated") Boolean isAutomated);
    
    // Analytics queries
    @Query("SELECT e.eventType, COUNT(e) FROM AccountLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.eventType")
    List<Object[]> countEventsByTypeInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e.triggeredBy, COUNT(e) FROM AccountLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.triggeredBy")
    List<Object[]> countEventsByTriggeredByInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e.channel, COUNT(e) FROM AccountLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.channel")
    List<Object[]> countEventsByChannelInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e.branchCode, COUNT(e) FROM AccountLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.branchCode")
    List<Object[]> countEventsByBranchInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
