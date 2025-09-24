package com.xypay.compliance.repository;

import com.xypay.compliance.domain.AMLTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AMLTransactionRepository extends JpaRepository<AMLTransaction, UUID> {

    List<AMLTransaction> findByCustomerIdOrderByTransactionDateDesc(UUID customerId);

    List<AMLTransaction> findByAccountIdOrderByTransactionDateDesc(UUID accountId);

    List<AMLTransaction> findByStatusOrderByTransactionDateDesc(String status);

    List<AMLTransaction> findByRiskLevelOrderByTransactionDateDesc(String riskLevel);

    @Query("SELECT aml FROM AMLTransaction aml WHERE aml.transactionDate BETWEEN :startDate AND :endDate ORDER BY aml.transactionDate DESC")
    List<AMLTransaction> findByTransactionDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                     @Param("endDate") LocalDateTime endDate);

    @Query("SELECT aml FROM AMLTransaction aml WHERE aml.riskScore >= :minScore ORDER BY aml.riskScore DESC")
    List<AMLTransaction> findByRiskScoreGreaterThanEqual(@Param("minScore") java.math.BigDecimal minScore);

    @Query("SELECT COUNT(aml) FROM AMLTransaction aml WHERE aml.customerId = :customerId AND aml.transactionDate >= :startDate")
    Long countTransactionsByCustomerSince(@Param("customerId") UUID customerId, 
                                         @Param("startDate") LocalDateTime startDate);

    @Query("SELECT SUM(aml.amount) FROM AMLTransaction aml WHERE aml.customerId = :customerId AND aml.transactionDate >= :startDate")
    java.math.BigDecimal sumTransactionAmountsByCustomerSince(@Param("customerId") UUID customerId, 
                                                             @Param("startDate") LocalDateTime startDate);
}
