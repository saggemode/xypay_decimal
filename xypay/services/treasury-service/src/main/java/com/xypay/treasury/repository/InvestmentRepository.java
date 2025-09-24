package com.xypay.treasury.repository;

import com.xypay.treasury.domain.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, UUID> {
    
    List<Investment> findByCurrencyAndStatus(String currency, String status);
    
    List<Investment> findByInvestmentTypeAndStatus(String investmentType, String status);
    
    List<Investment> findByRiskRatingAndStatus(String riskRating, String status);
    
    List<Investment> findByMaturityDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<Investment> findByMaturityDateBeforeAndStatus(LocalDate date, String status);
    
    @Query("SELECT SUM(i.currentValue) FROM Investment i WHERE i.currency = :currency AND i.status = :status")
    BigDecimal getTotalValueByCurrencyAndStatus(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT i FROM Investment i WHERE i.maturityDate BETWEEN :startDate AND :endDate AND i.status = :status")
    List<Investment> getInvestmentsMaturingBetween(@Param("startDate") LocalDate startDate, 
                                                   @Param("endDate") LocalDate endDate, 
                                                   @Param("status") String status);
    
    @Query("SELECT i.investmentType, SUM(i.currentValue) FROM Investment i WHERE i.currency = :currency AND i.status = :status GROUP BY i.investmentType")
    List<Object[]> getTotalValueByTypeAndCurrency(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT i FROM Investment i WHERE i.issuerName = :issuerName AND i.status = :status")
    List<Investment> getInvestmentsByIssuer(@Param("issuerName") String issuerName, @Param("status") String status);
}
