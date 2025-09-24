package com.xypay.loan.repository;

import com.xypay.loan.domain.AuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, UUID> {

    List<AuditTrail> findByEntityType(String entityType);

    List<AuditTrail> findByEntityId(UUID entityId);

    List<AuditTrail> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    List<AuditTrail> findByAction(String action);

    List<AuditTrail> findByUserId(String userId);

    List<AuditTrail> findByUserRole(String userRole);

    List<AuditTrail> findByComplianceFlag(Boolean complianceFlag);

    List<AuditTrail> findByRiskLevel(String riskLevel);

    List<AuditTrail> findByApprovalRequired(Boolean approvalRequired);

    List<AuditTrail> findByApprovedBy(String approvedBy);

    @Query("SELECT a FROM AuditTrail a WHERE a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.entityType = :entityType AND a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findByEntityTypeAndCreatedAtBetween(@Param("entityType") String entityType, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.userId = :userId AND a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findByUserIdAndCreatedAtBetween(@Param("userId") String userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.complianceFlag = true AND a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findComplianceAudits(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.riskLevel = :riskLevel AND a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findByRiskLevelAndCreatedAtBetween(@Param("riskLevel") String riskLevel, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.approvalRequired = true AND a.approvedBy IS NULL ORDER BY a.createdAt DESC")
    List<AuditTrail> findPendingApprovals();

    @Query("SELECT a FROM AuditTrail a WHERE a.approvedBy = :approvedBy AND a.approvalDate >= :startDate AND a.approvalDate <= :endDate ORDER BY a.approvalDate DESC")
    List<AuditTrail> findByApprovedByAndApprovalDateBetween(@Param("approvedBy") String approvedBy, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM AuditTrail a WHERE a.regulatoryRequirementId = :requirementId ORDER BY a.createdAt DESC")
    List<AuditTrail> findByRegulatoryRequirementId(@Param("requirementId") UUID requirementId);

    @Query("SELECT a FROM AuditTrail a WHERE a.sessionId = :sessionId ORDER BY a.createdAt DESC")
    List<AuditTrail> findBySessionId(@Param("sessionId") String sessionId);

    @Query("SELECT a FROM AuditTrail a WHERE a.requestId = :requestId ORDER BY a.createdAt DESC")
    List<AuditTrail> findByRequestId(@Param("requestId") String requestId);

    @Query("SELECT a FROM AuditTrail a WHERE a.ipAddress = :ipAddress AND a.createdAt >= :startDate AND a.createdAt <= :endDate ORDER BY a.createdAt DESC")
    List<AuditTrail> findByIpAddressAndCreatedAtBetween(@Param("ipAddress") String ipAddress, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM AuditTrail a WHERE a.entityType = :entityType AND a.createdAt >= :startDate AND a.createdAt <= :endDate")
    Long countByEntityTypeAndCreatedAtBetween(@Param("entityType") String entityType, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM AuditTrail a WHERE a.userId = :userId AND a.createdAt >= :startDate AND a.createdAt <= :endDate")
    Long countByUserIdAndCreatedAtBetween(@Param("userId") String userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM AuditTrail a WHERE a.complianceFlag = true AND a.createdAt >= :startDate AND a.createdAt <= :endDate")
    Long countComplianceAudits(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.entityType, COUNT(a) FROM AuditTrail a WHERE a.createdAt >= :startDate AND a.createdAt <= :endDate GROUP BY a.entityType")
    List<Object[]> countByEntityType(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.action, COUNT(a) FROM AuditTrail a WHERE a.createdAt >= :startDate AND a.createdAt <= :endDate GROUP BY a.action")
    List<Object[]> countByAction(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.riskLevel, COUNT(a) FROM AuditTrail a WHERE a.createdAt >= :startDate AND a.createdAt <= :endDate GROUP BY a.riskLevel")
    List<Object[]> countByRiskLevel(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a.userRole, COUNT(a) FROM AuditTrail a WHERE a.createdAt >= :startDate AND a.createdAt <= :endDate GROUP BY a.userRole")
    List<Object[]> countByUserRole(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
