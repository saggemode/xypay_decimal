package com.xypay.customer.repository;

import com.xypay.common.entity.CustomerSession;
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
public interface CustomerSessionRepository extends JpaRepository<CustomerSession, UUID> {
    
    // Basic queries
    Optional<CustomerSession> findBySessionToken(String sessionToken);
    List<CustomerSession> findByCustomerId(UUID customerId);
    List<CustomerSession> findByCorporateCustomerId(UUID corporateCustomerId);
    List<CustomerSession> findByStatus(CustomerSession.SessionStatus status);
    List<CustomerSession> findByDeviceId(String deviceId);
    
    // Advanced queries
    @Query("SELECT s FROM CustomerSession s WHERE s.sessionToken = :sessionToken AND s.isDeleted = false")
    Optional<CustomerSession> findActiveBySessionToken(@Param("sessionToken") String sessionToken);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.refreshToken = :refreshToken AND s.isDeleted = false")
    Optional<CustomerSession> findActiveByRefreshToken(@Param("refreshToken") String refreshToken);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.customer.id = :customerId AND s.status = 'ACTIVE' AND s.isDeleted = false")
    List<CustomerSession> findActiveByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.status = 'ACTIVE' AND s.isDeleted = false")
    List<CustomerSession> findActiveByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.status = :status AND s.isDeleted = false")
    Page<CustomerSession> findActiveByStatus(@Param("status") CustomerSession.SessionStatus status, Pageable pageable);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.deviceId = :deviceId AND s.status = 'ACTIVE' AND s.isDeleted = false")
    List<CustomerSession> findActiveByDeviceId(@Param("deviceId") String deviceId);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.ipAddress = :ipAddress AND s.status = 'ACTIVE' AND s.isDeleted = false")
    List<CustomerSession> findActiveByIpAddress(@Param("ipAddress") String ipAddress);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.expiresAt < :date AND s.isDeleted = false")
    List<CustomerSession> findExpiredSessions(@Param("date") LocalDateTime date);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.lastAccessedAt < :date AND s.isDeleted = false")
    List<CustomerSession> findInactiveSessions(@Param("date") LocalDateTime date);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.createdAt BETWEEN :startDate AND :endDate AND s.isDeleted = false")
    Page<CustomerSession> findSessionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.deviceType = :deviceType AND s.isDeleted = false")
    List<CustomerSession> findByDeviceType(@Param("deviceType") String deviceType);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.twoFactorVerified = :verified AND s.isDeleted = false")
    List<CustomerSession> findByTwoFactorVerified(@Param("verified") Boolean verified);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.biometricVerified = :verified AND s.isDeleted = false")
    List<CustomerSession> findByBiometricVerified(@Param("verified") Boolean verified);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.isSecure = :isSecure AND s.isDeleted = false")
    List<CustomerSession> findBySecurityStatus(@Param("isSecure") Boolean isSecure);
    
    @Query("SELECT COUNT(s) FROM CustomerSession s WHERE s.customer.id = :customerId AND s.status = 'ACTIVE' AND s.isDeleted = false")
    Long countActiveByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT COUNT(s) FROM CustomerSession s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.status = 'ACTIVE' AND s.isDeleted = false")
    Long countActiveByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT COUNT(s) FROM CustomerSession s WHERE s.status = :status AND s.isDeleted = false")
    Long countByStatus(@Param("status") CustomerSession.SessionStatus status);
    
    @Query("SELECT COUNT(s) FROM CustomerSession s WHERE s.deviceType = :deviceType AND s.isDeleted = false")
    Long countByDeviceType(@Param("deviceType") String deviceType);
    
    // Security queries
    @Query("SELECT s FROM CustomerSession s WHERE s.customer.id = :customerId AND s.status = 'ACTIVE' AND s.isDeleted = false ORDER BY s.lastAccessedAt DESC")
    List<CustomerSession> findActiveSessionsByCustomerIdOrderByLastAccess(@Param("customerId") UUID customerId);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.corporateCustomer.id = :corporateCustomerId AND s.status = 'ACTIVE' AND s.isDeleted = false ORDER BY s.lastAccessedAt DESC")
    List<CustomerSession> findActiveSessionsByCorporateCustomerIdOrderByLastAccess(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.ipAddress = :ipAddress AND s.createdAt > :date AND s.isDeleted = false")
    List<CustomerSession> findRecentSessionsByIpAddress(@Param("ipAddress") String ipAddress, @Param("date") LocalDateTime date);
    
    @Query("SELECT s FROM CustomerSession s WHERE s.deviceFingerprint = :deviceFingerprint AND s.createdAt > :date AND s.isDeleted = false")
    List<CustomerSession> findRecentSessionsByDeviceFingerprint(@Param("deviceFingerprint") String deviceFingerprint, @Param("date") LocalDateTime date);
}
