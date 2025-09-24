package com.xypay.customer.repository;

import com.xypay.common.entity.CustomerLifecycleEvent;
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
public interface CustomerLifecycleEventRepository extends JpaRepository<CustomerLifecycleEvent, UUID> {
    
    // Basic queries
    List<CustomerLifecycleEvent> findByCustomerId(UUID customerId);
    List<CustomerLifecycleEvent> findByCorporateCustomerId(UUID corporateCustomerId);
    List<CustomerLifecycleEvent> findByEventType(CustomerLifecycleEvent.EventType eventType);
    List<CustomerLifecycleEvent> findByTriggeredBy(String triggeredBy);
    
    // Advanced queries
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.customer.id = :customerId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByCustomerIdOrderByTimestamp(@Param("customerId") UUID customerId);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.corporateCustomer.id = :corporateCustomerId AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByCorporateCustomerIdOrderByTimestamp(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<CustomerLifecycleEvent> findActiveByEventType(@Param("eventType") CustomerLifecycleEvent.EventType eventType, Pageable pageable);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<CustomerLifecycleEvent> findActiveByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.isAutomated = :isAutomated AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<CustomerLifecycleEvent> findActiveByAutomationStatus(@Param("isAutomated") Boolean isAutomated, Pageable pageable);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.requiresApproval = :requiresApproval AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<CustomerLifecycleEvent> findActiveByApprovalRequired(@Param("requiresApproval") Boolean requiresApproval, Pageable pageable);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.triggeredBy = :triggeredBy AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    Page<CustomerLifecycleEvent> findActiveByTriggeredBy(@Param("triggeredBy") String triggeredBy, Pageable pageable);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.previousStatus = :status AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByPreviousStatus(@Param("status") String status);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.newStatus = :status AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByNewStatus(@Param("status") String status);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.customer.id = :customerId AND e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByCustomerIdAndEventType(@Param("customerId") UUID customerId, @Param("eventType") CustomerLifecycleEvent.EventType eventType);
    
    @Query("SELECT e FROM CustomerLifecycleEvent e WHERE e.corporateCustomer.id = :corporateCustomerId AND e.eventType = :eventType AND e.isDeleted = false ORDER BY e.eventTimestamp DESC")
    List<CustomerLifecycleEvent> findActiveByCorporateCustomerIdAndEventType(@Param("corporateCustomerId") UUID corporateCustomerId, @Param("eventType") CustomerLifecycleEvent.EventType eventType);
    
    @Query("SELECT COUNT(e) FROM CustomerLifecycleEvent e WHERE e.customer.id = :customerId AND e.isDeleted = false")
    Long countByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT COUNT(e) FROM CustomerLifecycleEvent e WHERE e.corporateCustomer.id = :corporateCustomerId AND e.isDeleted = false")
    Long countByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT COUNT(e) FROM CustomerLifecycleEvent e WHERE e.eventType = :eventType AND e.isDeleted = false")
    Long countByEventType(@Param("eventType") CustomerLifecycleEvent.EventType eventType);
    
    @Query("SELECT COUNT(e) FROM CustomerLifecycleEvent e WHERE e.isAutomated = :isAutomated AND e.isDeleted = false")
    Long countByAutomationStatus(@Param("isAutomated") Boolean isAutomated);
    
    // Analytics queries
    @Query("SELECT e.eventType, COUNT(e) FROM CustomerLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.eventType")
    List<Object[]> countEventsByTypeInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e.triggeredBy, COUNT(e) FROM CustomerLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.triggeredBy")
    List<Object[]> countEventsByTriggeredByInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e.isAutomated, COUNT(e) FROM CustomerLifecycleEvent e WHERE e.eventTimestamp BETWEEN :startDate AND :endDate AND e.isDeleted = false GROUP BY e.isAutomated")
    List<Object[]> countEventsByAutomationInDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
