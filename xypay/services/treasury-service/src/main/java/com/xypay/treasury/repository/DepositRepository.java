package com.xypay.treasury.repository;

import com.xypay.treasury.domain.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface DepositRepository extends JpaRepository<Deposit, UUID> {
    
    List<Deposit> findByCurrencyAndStatus(String currency, String status);
    
    List<Deposit> findByDepositTypeAndStatus(String depositType, String status);
    
    List<Deposit> findByBankNameAndStatus(String bankName, String status);
    
    List<Deposit> findByMaturityDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<Deposit> findByMaturityDateBeforeAndStatus(LocalDate date, String status);
    
    @Query("SELECT SUM(d.currentBalance) FROM Deposit d WHERE d.currency = :currency AND d.status = :status")
    BigDecimal getTotalBalanceByCurrencyAndStatus(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT d FROM Deposit d WHERE d.maturityDate BETWEEN :startDate AND :endDate AND d.status = :status")
    List<Deposit> getDepositsMaturingBetween(@Param("startDate") LocalDate startDate, 
                                             @Param("endDate") LocalDate endDate, 
                                             @Param("status") String status);
    
    @Query("SELECT d.depositType, SUM(d.currentBalance) FROM Deposit d WHERE d.currency = :currency AND d.status = :status GROUP BY d.depositType")
    List<Object[]> getTotalBalanceByTypeAndCurrency(@Param("currency") String currency, @Param("status") String status);
    
    @Query("SELECT d FROM Deposit d WHERE d.bankName = :bankName AND d.status = :status")
    List<Deposit> getDepositsByBank(@Param("bankName") String bankName, @Param("status") String status);
}
