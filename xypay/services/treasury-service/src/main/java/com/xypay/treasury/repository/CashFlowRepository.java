package com.xypay.treasury.repository;

import com.xypay.treasury.domain.CashFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CashFlowRepository extends JpaRepository<CashFlow, UUID> {
    
    List<CashFlow> findByCurrencyAndValueDateBetween(String currency, LocalDate startDate, LocalDate endDate);
    
    List<CashFlow> findByCurrencyAndStatus(String currency, String status);
    
    List<CashFlow> findByCurrencyAndFlowTypeAndValueDateBetween(String currency, String flowType, LocalDate startDate, LocalDate endDate);
    
    List<CashFlow> findByCurrencyAndCategoryAndValueDateBetween(String currency, String category, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(cf.amount) FROM CashFlow cf WHERE cf.currency = :currency AND cf.flowType = :flowType AND cf.valueDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByCurrencyAndFlowTypeAndDateRange(@Param("currency") String currency, 
                                                              @Param("flowType") String flowType, 
                                                              @Param("startDate") LocalDate startDate, 
                                                              @Param("endDate") LocalDate endDate);
    
    @Query("SELECT cf FROM CashFlow cf WHERE cf.currency = :currency AND cf.valueDate BETWEEN :startDate AND :endDate ORDER BY cf.valueDate ASC")
    List<CashFlow> getCashFlowsByCurrencyAndDateRange(@Param("currency") String currency, 
                                                      @Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
    
    @Query("SELECT cf.currency, SUM(cf.amount) FROM CashFlow cf WHERE cf.valueDate BETWEEN :startDate AND :endDate GROUP BY cf.currency")
    List<Object[]> getTotalAmountsByCurrencyAndDateRange(@Param("startDate") LocalDate startDate, 
                                                         @Param("endDate") LocalDate endDate);
}
