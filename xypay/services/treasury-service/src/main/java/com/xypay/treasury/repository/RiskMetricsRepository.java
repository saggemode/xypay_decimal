package com.xypay.treasury.repository;

import com.xypay.treasury.domain.RiskMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface RiskMetricsRepository extends JpaRepository<RiskMetrics, UUID> {
    
    List<RiskMetrics> findByCurrencyAndCalculationDateBetween(String currency, LocalDate startDate, LocalDate endDate);
    
    List<RiskMetrics> findByCurrencyOrderByCalculationDateDesc(String currency);
    
    RiskMetrics findTopByCurrencyOrderByCalculationDateDesc(String currency);
    
    @Query("SELECT rm FROM RiskMetrics rm WHERE rm.currency = :currency AND rm.calculationDate = :date")
    RiskMetrics findByCurrencyAndCalculationDate(@Param("currency") String currency, @Param("date") LocalDate date);
    
    @Query("SELECT rm FROM RiskMetrics rm WHERE rm.overallRiskRating = :rating AND rm.calculationDate >= :date")
    List<RiskMetrics> findByRiskRatingAndDateFrom(@Param("rating") String rating, @Param("date") LocalDate date);
    
    @Query("SELECT rm.currency, AVG(rm.creditRisk), AVG(rm.marketRisk), AVG(rm.operationalRisk), AVG(rm.liquidityRisk) FROM RiskMetrics rm WHERE rm.calculationDate BETWEEN :startDate AND :endDate GROUP BY rm.currency")
    List<Object[]> getAverageRiskMetricsByCurrencyAndDateRange(@Param("startDate") LocalDate startDate, 
                                                               @Param("endDate") LocalDate endDate);
}
