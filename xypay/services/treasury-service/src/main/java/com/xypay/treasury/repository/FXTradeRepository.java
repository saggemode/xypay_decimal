package com.xypay.treasury.repository;

import com.xypay.treasury.domain.FXTrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface FXTradeRepository extends JpaRepository<FXTrade, UUID> {
    
    List<FXTrade> findByBaseCurrencyAndStatus(String baseCurrency, String status);
    
    List<FXTrade> findByQuoteCurrencyAndStatus(String quoteCurrency, String status);
    
    List<FXTrade> findByTradeTypeAndStatus(String tradeType, String status);
    
    List<FXTrade> findByValueDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<FXTrade> findByCounterpartyAndStatus(String counterparty, String status);
    
    @Query("SELECT SUM(ft.baseAmount) FROM FXTrade ft WHERE ft.baseCurrency = :currency AND ft.status = :status")
    BigDecimal getTotalBaseAmountByCurrencyAndStatus(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT SUM(ft.quoteAmount) FROM FXTrade ft WHERE ft.quoteCurrency = :currency AND ft.status = :status")
    BigDecimal getTotalQuoteAmountByCurrencyAndStatus(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT ft FROM FXTrade ft WHERE ft.valueDate BETWEEN :startDate AND :endDate AND ft.status = :status")
    List<FXTrade> getTradesByValueDateRange(@Param("startDate") LocalDate startDate, 
                                            @Param("endDate") LocalDate endDate, 
                                            @Param("status") String status);
    
    @Query("SELECT ft.tradeType, COUNT(ft) FROM FXTrade ft WHERE ft.valueDate BETWEEN :startDate AND :endDate GROUP BY ft.tradeType")
    List<Object[]> getTradeCountsByTypeAndDateRange(@Param("startDate") LocalDate startDate, 
                                                    @Param("endDate") LocalDate endDate);
    
    @Query("SELECT ft FROM FXTrade ft WHERE ft.counterparty = :counterparty AND ft.status = :status")
    List<FXTrade> getTradesByCounterparty(@Param("counterparty") String counterparty, @Param("status") String status);
}
