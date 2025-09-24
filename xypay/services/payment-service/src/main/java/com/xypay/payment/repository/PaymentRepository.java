package com.xypay.payment.repository;

import com.xypay.payment.domain.Payment;
import com.xypay.payment.domain.enums.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    // Basic finder methods
    Optional<Payment> findByPaymentReference(String paymentReference);

    Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

    List<Payment> findByAccountIdOrderByPaymentDateDesc(UUID accountId);

    List<Payment> findByCustomerIdOrderByPaymentDateDesc(UUID customerId);

    List<Payment> findByMerchantIdOrderByPaymentDateDesc(String merchantId);

    List<Payment> findByStatusOrderByPaymentDateDesc(PaymentStatus status);

    List<Payment> findByPaymentTypeOrderByPaymentDateDesc(PaymentType paymentType);

    List<Payment> findByPaymentMethodOrderByPaymentDateDesc(PaymentMethod paymentMethod);

    List<Payment> findByChannelOrderByPaymentDateDesc(PaymentChannel channel);

    // Date range queries
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate ORDER BY p.paymentDate DESC")
    List<Payment> findByPaymentDateBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Payment> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.processedDate BETWEEN :startDate AND :endDate ORDER BY p.processedDate DESC")
    List<Payment> findByProcessedDateBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    // Account and customer queries
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.accountId = :accountId AND p.paymentDate >= :startDate")
    Long countPaymentsByAccountSince(@Param("accountId") UUID accountId, 
                                   @Param("startDate") LocalDateTime startDate);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.accountId = :accountId AND p.paymentDate >= :startDate AND p.status IN :statuses")
    BigDecimal sumPaymentsByAccountSince(@Param("accountId") UUID accountId, 
                                       @Param("startDate") LocalDateTime startDate,
                                       @Param("statuses") List<PaymentStatus> statuses);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.accountId = :accountId AND p.paymentDate >= :startDate AND p.status = 'COMPLETED'")
    BigDecimal sumPaymentsByAccountSince(@Param("accountId") UUID accountId, 
                                       @Param("startDate") LocalDateTime startDate);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.customerId = :customerId AND p.paymentDate >= :startDate")
    Long countPaymentsByCustomerSince(@Param("customerId") UUID customerId, 
                                    @Param("startDate") LocalDateTime startDate);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.customerId = :customerId AND p.paymentDate >= :startDate AND p.status IN :statuses")
    BigDecimal sumPaymentsByCustomerSince(@Param("customerId") UUID customerId, 
                                        @Param("startDate") LocalDateTime startDate,
                                        @Param("statuses") List<PaymentStatus> statuses);

    // Status-based queries
    @Query("SELECT p FROM Payment p WHERE p.status IN :statuses ORDER BY p.paymentDate DESC")
    List<Payment> findByStatusIn(@Param("statuses") List<PaymentStatus> statuses);

    @Query("SELECT p FROM Payment p WHERE p.status IN :statuses AND p.paymentDate >= :startDate ORDER BY p.paymentDate DESC")
    List<Payment> findByStatusInAndPaymentDateAfter(@Param("statuses") List<PaymentStatus> statuses, 
                                                   @Param("startDate") LocalDateTime startDate);

    // Payment type and method queries
    @Query("SELECT p FROM Payment p WHERE p.paymentType IN :paymentTypes ORDER BY p.paymentDate DESC")
    List<Payment> findByPaymentTypeIn(@Param("paymentTypes") List<PaymentType> paymentTypes);

    @Query("SELECT p FROM Payment p WHERE p.paymentMethod IN :paymentMethods ORDER BY p.paymentDate DESC")
    List<Payment> findByPaymentMethodIn(@Param("paymentMethods") List<PaymentMethod> paymentMethods);

    @Query("SELECT p FROM Payment p WHERE p.channel IN :channels ORDER BY p.paymentDate DESC")
    List<Payment> findByChannelIn(@Param("channels") List<PaymentChannel> channels);

    // Amount-based queries
    @Query("SELECT p FROM Payment p WHERE p.amount >= :minAmount AND p.amount <= :maxAmount ORDER BY p.paymentDate DESC")
    List<Payment> findByAmountBetween(@Param("minAmount") BigDecimal minAmount, 
                                    @Param("maxAmount") BigDecimal maxAmount);

    @Query("SELECT p FROM Payment p WHERE p.amount >= :minAmount ORDER BY p.paymentDate DESC")
    List<Payment> findByAmountGreaterThanEqual(@Param("minAmount") BigDecimal minAmount);

    @Query("SELECT p FROM Payment p WHERE p.amount <= :maxAmount ORDER BY p.paymentDate DESC")
    List<Payment> findByAmountLessThanEqual(@Param("maxAmount") BigDecimal maxAmount);

    // Currency queries
    @Query("SELECT p FROM Payment p WHERE p.currency = :currency ORDER BY p.paymentDate DESC")
    List<Payment> findByCurrency(@Param("currency") Currency currency);

    @Query("SELECT p FROM Payment p WHERE p.currency IN :currencies ORDER BY p.paymentDate DESC")
    List<Payment> findByCurrencyIn(@Param("currencies") List<Currency> currencies);

    // Gateway queries
    @Query("SELECT p FROM Payment p WHERE p.gatewayName = :gatewayName ORDER BY p.paymentDate DESC")
    List<Payment> findByGatewayName(@Param("gatewayName") String gatewayName);

    @Query("SELECT p FROM Payment p WHERE p.gatewayCode = :gatewayCode ORDER BY p.paymentDate DESC")
    List<Payment> findByGatewayCode(@Param("gatewayCode") String gatewayCode);

    @Query("SELECT p FROM Payment p WHERE p.gatewayTransactionId IS NOT NULL ORDER BY p.paymentDate DESC")
    List<Payment> findByGatewayTransactionIdIsNotNull();

    // Refund queries
    @Query("SELECT p FROM Payment p WHERE p.parentPaymentId = :parentPaymentId ORDER BY p.createdAt DESC")
    List<Payment> findByParentPaymentIdOrderByCreatedAtDesc(@Param("parentPaymentId") UUID parentPaymentId);

    @Query("SELECT p FROM Payment p WHERE p.paymentType = 'REFUND' ORDER BY p.paymentDate DESC")
    List<Payment> findRefundPayments();

    @Query("SELECT p FROM Payment p WHERE p.paymentType = 'REFUND' AND p.accountId = :accountId ORDER BY p.paymentDate DESC")
    List<Payment> findRefundPaymentsByAccount(@Param("accountId") UUID accountId);

    @Query("SELECT p FROM Payment p WHERE p.paymentType = 'REFUND' AND p.customerId = :customerId ORDER BY p.paymentDate DESC")
    List<Payment> findRefundPaymentsByCustomer(@Param("customerId") UUID customerId);

    // Webhook queries
    @Query("SELECT p FROM Payment p WHERE p.webhookStatus = :webhookStatus AND p.webhookAttempts < :maxAttempts ORDER BY p.webhookLastAttempt ASC")
    List<Payment> findByWebhookStatusAndWebhookAttemptsLessThan(@Param("webhookStatus") String webhookStatus, 
                                                              @Param("maxAttempts") Integer maxAttempts);

    @Query("SELECT p FROM Payment p WHERE p.webhookUrl IS NOT NULL AND p.webhookStatus = 'FAILED' ORDER BY p.webhookLastAttempt ASC")
    List<Payment> findFailedWebhookPayments();

    // Risk and fraud queries
    @Query("SELECT p FROM Payment p WHERE p.riskScore >= :minRiskScore ORDER BY p.riskScore DESC")
    List<Payment> findByRiskScoreGreaterThanEqual(@Param("minRiskScore") BigDecimal minRiskScore);

    @Query("SELECT p FROM Payment p WHERE p.fraudCheckStatus = :fraudCheckStatus ORDER BY p.paymentDate DESC")
    List<Payment> findByFraudCheckStatus(@Param("fraudCheckStatus") String fraudCheckStatus);

    @Query("SELECT p FROM Payment p WHERE p.complianceStatus = :complianceStatus ORDER BY p.paymentDate DESC")
    List<Payment> findByComplianceStatus(@Param("complianceStatus") String complianceStatus);

    // Error queries
    @Query("SELECT p FROM Payment p WHERE p.errorCode IS NOT NULL ORDER BY p.paymentDate DESC")
    List<Payment> findPaymentsWithErrors();

    @Query("SELECT p FROM Payment p WHERE p.errorCode = :errorCode ORDER BY p.paymentDate DESC")
    List<Payment> findByErrorCode(@Param("errorCode") String errorCode);

    @Query("SELECT p FROM Payment p WHERE p.retryCount >= :minRetryCount ORDER BY p.paymentDate DESC")
    List<Payment> findByRetryCountGreaterThanEqual(@Param("minRetryCount") Integer minRetryCount);

    // Complex queries with multiple criteria
    @Query("SELECT p FROM Payment p WHERE p.accountId = :accountId AND p.status IN :statuses AND p.paymentDate BETWEEN :startDate AND :endDate ORDER BY p.paymentDate DESC")
    List<Payment> findByAccountIdAndStatusInAndPaymentDateBetween(@Param("accountId") UUID accountId,
                                                                @Param("statuses") List<PaymentStatus> statuses,
                                                                @Param("startDate") LocalDateTime startDate,
                                                                @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.customerId = :customerId AND p.paymentType IN :paymentTypes AND p.amount >= :minAmount ORDER BY p.paymentDate DESC")
    List<Payment> findByCustomerIdAndPaymentTypeInAndAmountGreaterThanEqual(@Param("customerId") UUID customerId,
                                                                          @Param("paymentTypes") List<PaymentType> paymentTypes,
                                                                          @Param("minAmount") BigDecimal minAmount);

    @Query("SELECT p FROM Payment p WHERE p.merchantId = :merchantId AND p.status = :status AND p.paymentDate >= :startDate ORDER BY p.paymentDate DESC")
    List<Payment> findByMerchantIdAndStatusAndPaymentDateAfter(@Param("merchantId") String merchantId,
                                                             @Param("status") PaymentStatus status,
                                                             @Param("startDate") LocalDateTime startDate);

    // Aggregation queries
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.accountId = :accountId AND p.status = :status")
    Long countByAccountIdAndStatus(@Param("accountId") UUID accountId, @Param("status") PaymentStatus status);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.customerId = :customerId AND p.status = :status")
    Long countByCustomerIdAndStatus(@Param("customerId") UUID customerId, @Param("status") PaymentStatus status);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.merchantId = :merchantId AND p.status = :status")
    Long countByMerchantIdAndStatus(@Param("merchantId") String merchantId, @Param("status") PaymentStatus status);

    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.accountId = :accountId AND p.status = :status AND p.paymentDate >= :startDate")
    BigDecimal getAverageAmountByAccountIdAndStatusAndDateAfter(@Param("accountId") UUID accountId,
                                                              @Param("status") PaymentStatus status,
                                                              @Param("startDate") LocalDateTime startDate);

    @Query("SELECT MAX(p.amount) FROM Payment p WHERE p.accountId = :accountId AND p.status = :status AND p.paymentDate >= :startDate")
    BigDecimal getMaxAmountByAccountIdAndStatusAndDateAfter(@Param("accountId") UUID accountId,
                                                          @Param("status") PaymentStatus status,
                                                          @Param("startDate") LocalDateTime startDate);

    @Query("SELECT MIN(p.amount) FROM Payment p WHERE p.accountId = :accountId AND p.status = :status AND p.paymentDate >= :startDate")
    BigDecimal getMinAmountByAccountIdAndStatusAndDateAfter(@Param("accountId") UUID accountId,
                                                          @Param("status") PaymentStatus status,
                                                          @Param("startDate") LocalDateTime startDate);

    // Pagination support
    Page<Payment> findByAccountIdOrderByPaymentDateDesc(UUID accountId, Pageable pageable);

    Page<Payment> findByCustomerIdOrderByPaymentDateDesc(UUID customerId, Pageable pageable);

    Page<Payment> findByMerchantIdOrderByPaymentDateDesc(String merchantId, Pageable pageable);

    Page<Payment> findByStatusOrderByPaymentDateDesc(PaymentStatus status, Pageable pageable);

    Page<Payment> findByPaymentTypeOrderByPaymentDateDesc(PaymentType paymentType, Pageable pageable);

    Page<Payment> findByPaymentMethodOrderByPaymentDateDesc(PaymentMethod paymentMethod, Pageable pageable);

    Page<Payment> findByChannelOrderByPaymentDateDesc(PaymentChannel channel, Pageable pageable);

    // Search queries
    @Query("SELECT p FROM Payment p WHERE p.paymentReference LIKE %:searchTerm% OR p.externalReference LIKE %:searchTerm% OR p.gatewayTransactionId LIKE %:searchTerm% ORDER BY p.paymentDate DESC")
    List<Payment> searchByReference(@Param("searchTerm") String searchTerm);

    @Query("SELECT p FROM Payment p WHERE p.merchantName LIKE %:searchTerm% ORDER BY p.paymentDate DESC")
    List<Payment> searchByMerchantName(@Param("searchTerm") String searchTerm);

    @Query("SELECT p FROM Payment p WHERE p.description LIKE %:searchTerm% ORDER BY p.paymentDate DESC")
    List<Payment> searchByDescription(@Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT p.paymentType, COUNT(p), SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :startDate GROUP BY p.paymentType")
    List<Object[]> getPaymentTypeStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT p.status, COUNT(p), SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :startDate GROUP BY p.status")
    List<Object[]> getPaymentStatusStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT p.currency, COUNT(p), SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :startDate GROUP BY p.currency")
    List<Object[]> getCurrencyStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT p.channel, COUNT(p), SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :startDate GROUP BY p.channel")
    List<Object[]> getChannelStatistics(@Param("startDate") LocalDateTime startDate);

    // Recent activity queries
    @Query("SELECT p FROM Payment p WHERE p.accountId = :accountId AND p.paymentDate >= :startDate ORDER BY p.paymentDate DESC")
    List<Payment> findRecentPaymentsByAccount(@Param("accountId") UUID accountId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT p FROM Payment p WHERE p.customerId = :customerId AND p.paymentDate >= :startDate ORDER BY p.paymentDate DESC")
    List<Payment> findRecentPaymentsByCustomer(@Param("customerId") UUID customerId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT p FROM Payment p WHERE p.merchantId = :merchantId AND p.paymentDate >= :startDate ORDER BY p.paymentDate DESC")
    List<Payment> findRecentPaymentsByMerchant(@Param("merchantId") String merchantId, @Param("startDate") LocalDateTime startDate);
}
