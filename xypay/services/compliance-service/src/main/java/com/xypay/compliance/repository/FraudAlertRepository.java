package com.xypay.compliance.repository;

import com.xypay.compliance.domain.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {

    List<FraudAlert> findByCustomerIdOrderByAlertDateDesc(UUID customerId);

    List<FraudAlert> findByAccountIdOrderByAlertDateDesc(UUID accountId);

    List<FraudAlert> findByStatusOrderByAlertDateDesc(String status);

    List<FraudAlert> findByRiskLevelOrderByAlertDateDesc(String riskLevel);

    List<FraudAlert> findByFraudTypeOrderByAlertDateDesc(String fraudType);

    @Query("SELECT fa FROM FraudAlert fa WHERE fa.alertDate BETWEEN :startDate AND :endDate ORDER BY fa.alertDate DESC")
    List<FraudAlert> findByAlertDateBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT fa FROM FraudAlert fa WHERE fa.riskScore >= :minScore ORDER BY fa.riskScore DESC")
    List<FraudAlert> findByRiskScoreGreaterThanEqual(@Param("minScore") java.math.BigDecimal minScore);

    @Query("SELECT COUNT(fa) FROM FraudAlert fa WHERE fa.status = 'OPEN'")
    Long countOpenAlerts();

    @Query("SELECT COUNT(fa) FROM FraudAlert fa WHERE fa.customerId = :customerId AND fa.status = 'CONFIRMED_FRAUD'")
    Long countConfirmedFraudByCustomer(@Param("customerId") UUID customerId);
}
