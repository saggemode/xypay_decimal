package com.xypay.customer.repository;

import com.xypay.common.entity.CustomerAuthentication;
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
public interface CustomerAuthenticationRepository extends JpaRepository<CustomerAuthentication, UUID> {
    
    // Basic queries
    Optional<CustomerAuthentication> findByUsername(String username);
    List<CustomerAuthentication> findByCustomerId(UUID customerId);
    List<CustomerAuthentication> findByCorporateCustomerId(UUID corporateCustomerId);
    List<CustomerAuthentication> findByStatus(CustomerAuthentication.AuthStatus status);
    
    // Advanced queries
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.username = :username AND a.isDeleted = false")
    Optional<CustomerAuthentication> findActiveByUsername(@Param("username") String username);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.customer.id = :customerId AND a.isDeleted = false")
    Optional<CustomerAuthentication> findActiveByCustomerId(@Param("customerId") UUID customerId);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.corporateCustomer.id = :corporateCustomerId AND a.isDeleted = false")
    Optional<CustomerAuthentication> findActiveByCorporateCustomerId(@Param("corporateCustomerId") UUID corporateCustomerId);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.status = :status AND a.isDeleted = false")
    Page<CustomerAuthentication> findActiveByStatus(@Param("status") CustomerAuthentication.AuthStatus status, Pageable pageable);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.twoFactorEnabled = :enabled AND a.isDeleted = false")
    List<CustomerAuthentication> findByTwoFactorEnabled(@Param("enabled") Boolean enabled);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.biometricEnabled = :enabled AND a.isDeleted = false")
    List<CustomerAuthentication> findByBiometricEnabled(@Param("enabled") Boolean enabled);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.failedLoginAttempts >= :attempts AND a.isDeleted = false")
    List<CustomerAuthentication> findByFailedLoginAttempts(@Param("attempts") Integer attempts);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.lockedUntil > :date AND a.isDeleted = false")
    List<CustomerAuthentication> findLockedAccounts(@Param("date") LocalDateTime date);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.passwordExpiresAt < :date AND a.isDeleted = false")
    List<CustomerAuthentication> findExpiredPasswords(@Param("date") LocalDateTime date);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.lastLoginAt < :date AND a.isDeleted = false")
    List<CustomerAuthentication> findInactiveAccounts(@Param("date") LocalDateTime date);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.lastLoginAt BETWEEN :startDate AND :endDate AND a.isDeleted = false")
    List<CustomerAuthentication> findActiveAccountsBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.deviceFingerprint = :deviceFingerprint AND a.isDeleted = false")
    List<CustomerAuthentication> findByDeviceFingerprint(@Param("deviceFingerprint") String deviceFingerprint);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.lastLoginIp = :ipAddress AND a.isDeleted = false")
    List<CustomerAuthentication> findByLastLoginIp(@Param("ipAddress") String ipAddress);
    
    @Query("SELECT COUNT(a) FROM CustomerAuthentication a WHERE a.status = :status AND a.isDeleted = false")
    Long countByStatus(@Param("status") CustomerAuthentication.AuthStatus status);
    
    @Query("SELECT COUNT(a) FROM CustomerAuthentication a WHERE a.twoFactorEnabled = :enabled AND a.isDeleted = false")
    Long countByTwoFactorEnabled(@Param("enabled") Boolean enabled);
    
    @Query("SELECT COUNT(a) FROM CustomerAuthentication a WHERE a.biometricEnabled = :enabled AND a.isDeleted = false")
    Long countByBiometricEnabled(@Param("enabled") Boolean enabled);
    
    // Security queries
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.failedLoginAttempts >= 3 AND a.isDeleted = false")
    List<CustomerAuthentication> findAccountsWithMultipleFailedAttempts();
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.lockedUntil IS NOT NULL AND a.lockedUntil > :date AND a.isDeleted = false")
    List<CustomerAuthentication> findCurrentlyLockedAccounts(@Param("date") LocalDateTime date);
    
    @Query("SELECT a FROM CustomerAuthentication a WHERE a.passwordExpiresAt IS NOT NULL AND a.passwordExpiresAt < :date AND a.isDeleted = false")
    List<CustomerAuthentication> findAccountsWithExpiredPasswords(@Param("date") LocalDateTime date);
}
