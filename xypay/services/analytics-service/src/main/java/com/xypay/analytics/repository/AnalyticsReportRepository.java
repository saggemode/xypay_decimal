package com.xypay.analytics.repository;

import com.xypay.analytics.domain.AnalyticsReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AnalyticsReportRepository extends JpaRepository<AnalyticsReport, UUID> {
    
    List<AnalyticsReport> findByReportType(String reportType);
    
    List<AnalyticsReport> findByStatus(String status);
    
    List<AnalyticsReport> findByFromDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<AnalyticsReport> findByCreatedAtBetween(java.time.LocalDateTime startDateTime, java.time.LocalDateTime endDateTime);
}
