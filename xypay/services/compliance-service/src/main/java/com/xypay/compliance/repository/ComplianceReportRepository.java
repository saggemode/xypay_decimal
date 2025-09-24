package com.xypay.compliance.repository;

import com.xypay.compliance.domain.ComplianceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ComplianceReportRepository extends JpaRepository<ComplianceReport, UUID> {

    Optional<ComplianceReport> findByReportReference(String reportReference);

    List<ComplianceReport> findByReportTypeOrderByCreatedAtDesc(String reportType);

    List<ComplianceReport> findByStatusOrderByCreatedAtDesc(String status);

    @Query("SELECT cr FROM ComplianceReport cr WHERE cr.reportingPeriodStart <= :date AND cr.reportingPeriodEnd >= :date")
    List<ComplianceReport> findReportsForDate(@Param("date") LocalDate date);

    @Query("SELECT cr FROM ComplianceReport cr WHERE cr.reportingPeriodStart BETWEEN :startDate AND :endDate")
    List<ComplianceReport> findReportsByPeriod(@Param("startDate") LocalDate startDate, 
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT cr FROM ComplianceReport cr WHERE cr.submittedTo = :regulator ORDER BY cr.submissionDate DESC")
    List<ComplianceReport> findReportsByRegulator(@Param("regulator") String regulator);
}
