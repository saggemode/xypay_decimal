package com.xypay.treasury.repository;

import com.xypay.treasury.domain.LiquidityPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LiquidityPositionRepository extends JpaRepository<LiquidityPosition, UUID> {
    
    List<LiquidityPosition> findByCurrencyAndPositionDateBetween(String currency, LocalDate startDate, LocalDate endDate);
    
    List<LiquidityPosition> findByCurrencyOrderByPositionDateDesc(String currency);
    
    LiquidityPosition findTopByCurrencyOrderByPositionDateDesc(String currency);
    
    @Query("SELECT lp FROM LiquidityPosition lp WHERE lp.currency = :currency AND lp.positionDate = :date")
    LiquidityPosition findByCurrencyAndPositionDate(@Param("currency") String currency, @Param("date") LocalDate date);
    
    @Query("SELECT lp FROM LiquidityPosition lp WHERE lp.liquidityRiskLevel = :riskLevel AND lp.positionDate >= :date")
    List<LiquidityPosition> findByRiskLevelAndDateFrom(@Param("riskLevel") String riskLevel, @Param("date") LocalDate date);
    
    @Query("SELECT lp.currency, AVG(lp.liquidityRatio) FROM LiquidityPosition lp WHERE lp.positionDate BETWEEN :startDate AND :endDate GROUP BY lp.currency")
    List<Object[]> getAverageLiquidityRatiosByCurrencyAndDateRange(@Param("startDate") LocalDate startDate, 
                                                                   @Param("endDate") LocalDate endDate);
}
