package com.xypay.loan.repository;

import com.xypay.loan.domain.PortfolioMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PortfolioMetricsRepository extends JpaRepository<PortfolioMetrics, UUID> {

    List<PortfolioMetrics> findByCalculationDateOrderByCalculationDateDesc(LocalDate calculationDate);

    List<PortfolioMetrics> findByCalculationDateBetweenOrderByCalculationDateDesc(LocalDate startDate, LocalDate endDate);

    Optional<PortfolioMetrics> findFirstByOrderByCalculationDateDesc();

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.totalLoans > :minLoans ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsWithMinLoans(@Param("minLoans") Long minLoans);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.defaultRate > :maxDefaultRate ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsWithHighDefaultRate(@Param("maxDefaultRate") java.math.BigDecimal maxDefaultRate);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.capitalAdequacyRatio < :minCapitalRatio ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsWithLowCapitalRatio(@Param("minCapitalRatio") java.math.BigDecimal minCapitalRatio);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.liquidityRatio < :minLiquidityRatio ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsWithLowLiquidityRatio(@Param("minLiquidityRatio") java.math.BigDecimal minLiquidityRatio);

    @Query("SELECT p FROM PortfolioMetrics p WHERE p.concentrationRisk > :maxConcentrationRisk ORDER BY p.calculationDate DESC")
    List<PortfolioMetrics> findMetricsWithHighConcentrationRisk(@Param("maxConcentrationRisk") java.math.BigDecimal maxConcentrationRisk);

    @Query("SELECT p FROM PortfolioMetrics p ORDER BY p.calculationDate DESC LIMIT :limit")
    List<PortfolioMetrics> findLatestMetrics(@Param("limit") Integer limit);

    @Query("SELECT AVG(p.defaultRate) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    java.math.BigDecimal getAverageDefaultRate(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT AVG(p.capitalAdequacyRatio) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    java.math.BigDecimal getAverageCapitalAdequacyRatio(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT AVG(p.liquidityRatio) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    java.math.BigDecimal getAverageLiquidityRatio(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT AVG(p.concentrationRisk) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    java.math.BigDecimal getAverageConcentrationRisk(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.totalLoans) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    Long getTotalLoansInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.totalExposure) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    java.math.BigDecimal getTotalExposureInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT p.calculationDate, p.totalLoans, p.totalExposure, p.defaultRate, p.capitalAdequacyRatio, p.liquidityRatio FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate ORDER BY p.calculationDate")
    List<Object[]> getMetricsTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT p.calculationDate, p.sectorConcentration FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate ORDER BY p.calculationDate")
    List<Object[]> getSectorConcentrationTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT p.calculationDate, p.riskDistribution FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate ORDER BY p.calculationDate")
    List<Object[]> getRiskDistributionTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(p) FROM PortfolioMetrics p WHERE p.calculationDate >= :startDate AND p.calculationDate <= :endDate")
    Long countMetricsInPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
