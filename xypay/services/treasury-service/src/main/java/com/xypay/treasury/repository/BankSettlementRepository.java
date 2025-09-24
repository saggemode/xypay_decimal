package com.xypay.treasury.repository;

import com.xypay.treasury.domain.BankSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface BankSettlementRepository extends JpaRepository<BankSettlement, UUID> {
    
    List<BankSettlement> findByCurrencyAndValueDateBetween(String currency, LocalDate startDate, LocalDate endDate);
    
    List<BankSettlement> findByStatus(String status);
    
    List<BankSettlement> findBySettlementTypeAndStatus(String settlementType, String status);
    
    List<BankSettlement> findBySourceBankCodeAndStatus(String sourceBankCode, String status);
    
    List<BankSettlement> findByDestinationBankCodeAndStatus(String destinationBankCode, String status);
    
    @Query("SELECT SUM(bs.amount) FROM BankSettlement bs WHERE bs.currency = :currency AND bs.status = :status AND bs.valueDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalAmountByCurrencyAndStatusAndDateRange(@Param("currency") String currency, 
                                                            @Param("status") String status, 
                                                            @Param("startDate") LocalDate startDate, 
                                                            @Param("endDate") LocalDate endDate);
    
    @Query("SELECT bs FROM BankSettlement bs WHERE bs.status = :status AND bs.valueDate <= :date ORDER BY bs.priority DESC, bs.valueDate ASC")
    List<BankSettlement> getPendingSettlementsByDate(@Param("status") String status, @Param("date") LocalDate date);
    
    @Query("SELECT bs.settlementType, COUNT(bs) FROM BankSettlement bs WHERE bs.valueDate BETWEEN :startDate AND :endDate GROUP BY bs.settlementType")
    List<Object[]> getSettlementCountsByTypeAndDateRange(@Param("startDate") LocalDate startDate, 
                                                         @Param("endDate") LocalDate endDate);
}
