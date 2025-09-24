package com.xypay.loan.repository;

import com.xypay.loan.domain.ComplianceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ComplianceReportRepository extends JpaRepository<ComplianceReport, UUID> {

    List<ComplianceReport> findByReportType(String reportType);

    List<ComplianceReport> findByReportStatus(String reportStatus);

    List<ComplianceReport> findByReportTypeAndReportStatus(String reportType, String reportStatus);

    List<ComplianceReport> findByRegulatoryAuthority(String regulatoryAuthority);

    List<ComplianceReport> findByReportingFrequency(String reportingFrequency);

    List<ComplianceReport> findByIsAutomated(Boolean isAutomated);

    @Query("SELECT r FROM ComplianceReport r WHERE r.reportingPeriodStart >= :startDate AND r.reportingPeriodEnd <= :endDate")
    List<ComplianceReport> findByReportingPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT r FROM ComplianceReport r WHERE r.dueDate < :currentDate AND r.reportStatus IN ('DRAFT', 'GENERATED')")
    List<ComplianceReport> findOverdueReports(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT r FROM ComplianceReport r WHERE r.submissionDate >= :startDate AND r.submissionDate <= :endDate")
    List<ComplianceReport> findSubmittedReports(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT r FROM ComplianceReport r WHERE r.generatedBy = :generatedBy ORDER BY r.createdAt DESC")
    List<ComplianceReport> findByGeneratedBy(@Param("generatedBy") String generatedBy);

    @Query("SELECT r FROM ComplianceReport r WHERE r.approvedBy = :approvedBy ORDER BY r.updatedAt DESC")
    List<ComplianceReport> findByApprovedBy(@Param("approvedBy") String approvedBy);

    @Query("SELECT r FROM ComplianceReport r WHERE r.submittedBy = :submittedBy ORDER BY r.submissionDate DESC")
    List<ComplianceReport> findBySubmittedBy(@Param("submittedBy") String submittedBy);

    @Query("SELECT r FROM ComplianceReport r WHERE r.nextGenerationDate <= :currentDate AND r.isAutomated = true")
    List<ComplianceReport> findReportsDueForGeneration(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT COUNT(r) FROM ComplianceReport r WHERE r.reportType = :reportType AND r.reportStatus = :status")
    Long countByReportTypeAndStatus(@Param("reportType") String reportType, @Param("status") String status);

    @Query("SELECT r.reportType, COUNT(r) FROM ComplianceReport r GROUP BY r.reportType")
    List<Object[]> countReportsByType();

    @Query("SELECT r.regulatoryAuthority, COUNT(r) FROM ComplianceReport r GROUP BY r.regulatoryAuthority")
    List<Object[]> countReportsByAuthority();

    @Query("SELECT r.reportStatus, COUNT(r) FROM ComplianceReport r GROUP BY r.reportStatus")
    List<Object[]> countReportsByStatus();
}
