package com.xypay.loan.repository;

import com.xypay.loan.domain.RegulatoryRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegulatoryRequirementRepository extends JpaRepository<RegulatoryRequirement, UUID> {

    Optional<RegulatoryRequirement> findByRequirementCode(String requirementCode);

    List<RegulatoryRequirement> findByRegulatoryAuthority(String regulatoryAuthority);

    List<RegulatoryRequirement> findByReportingFrequency(String reportingFrequency);

    List<RegulatoryRequirement> findByIsActive(Boolean isActive);

    List<RegulatoryRequirement> findByIsMandatory(Boolean isMandatory);

    List<RegulatoryRequirement> findByRegulatoryAuthorityAndIsActive(String regulatoryAuthority, Boolean isActive);

    List<RegulatoryRequirement> findByReportingFrequencyAndIsActive(String reportingFrequency, Boolean isActive);

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.effectiveDate <= :currentDate AND (r.expiryDate IS NULL OR r.expiryDate >= :currentDate) AND r.isActive = true")
    List<RegulatoryRequirement> findActiveRequirements(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.effectiveDate > :currentDate AND r.isActive = true")
    List<RegulatoryRequirement> findUpcomingRequirements(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.expiryDate < :currentDate AND r.isActive = true")
    List<RegulatoryRequirement> findExpiredRequirements(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.reportingDeadlineDays <= :days AND r.isActive = true")
    List<RegulatoryRequirement> findRequirementsDueSoon(@Param("days") Integer days);

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.penaltyAmount > 0 AND r.isActive = true")
    List<RegulatoryRequirement> findRequirementsWithPenalties();

    @Query("SELECT r FROM RegulatoryRequirement r WHERE r.reportFormat = :format AND r.isActive = true")
    List<RegulatoryRequirement> findByReportFormat(@Param("format") String format);

    @Query("SELECT COUNT(r) FROM RegulatoryRequirement r WHERE r.regulatoryAuthority = :authority AND r.isActive = true")
    Long countByRegulatoryAuthority(@Param("authority") String authority);

    @Query("SELECT COUNT(r) FROM RegulatoryRequirement r WHERE r.reportingFrequency = :frequency AND r.isActive = true")
    Long countByReportingFrequency(@Param("frequency") String frequency);

    @Query("SELECT r.regulatoryAuthority, COUNT(r) FROM RegulatoryRequirement r WHERE r.isActive = true GROUP BY r.regulatoryAuthority")
    List<Object[]> countRequirementsByAuthority();

    @Query("SELECT r.reportingFrequency, COUNT(r) FROM RegulatoryRequirement r WHERE r.isActive = true GROUP BY r.reportingFrequency")
    List<Object[]> countRequirementsByFrequency();

    @Query("SELECT r.isMandatory, COUNT(r) FROM RegulatoryRequirement r WHERE r.isActive = true GROUP BY r.isMandatory")
    List<Object[]> countRequirementsByMandatory();
}
