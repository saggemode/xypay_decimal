package com.xypay.transaction.repository;

import com.xypay.transaction.domain.Transaction;
import com.xypay.transaction.domain.TransactionStatus;
import com.xypay.transaction.domain.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    
    // Basic queries
    List<Transaction> findByAccountIdOrderByTransactionDateDesc(UUID accountId);
    
    List<Transaction> findByTransactionReference(String transactionReference);
    
    List<Transaction> findByStatus(TransactionStatus status);
    
    List<Transaction> findByTransactionType(TransactionType transactionType);
    
    // Advanced queries
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdAndDateRange(@Param("accountId") UUID accountId, 
                                                  @Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.transactionType = :transactionType ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdAndTransactionType(@Param("accountId") UUID accountId, 
                                                       @Param("transactionType") TransactionType transactionType);
    
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.status = :status ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdAndStatus(@Param("accountId") UUID accountId, 
                                              @Param("status") TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE t.counterpartAccountId = :accountId ORDER BY t.transactionDate DESC")
    List<Transaction> findByCounterpartAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT t FROM Transaction t WHERE t.parentTransactionId = :parentTransactionId ORDER BY t.transactionDate DESC")
    List<Transaction> findByParentTransactionId(@Param("parentTransactionId") UUID parentTransactionId);
    
    @Query("SELECT t FROM Transaction t WHERE t.standingInstructionId = :standingInstructionId ORDER BY t.transactionDate DESC")
    List<Transaction> findByStandingInstructionId(@Param("standingInstructionId") UUID standingInstructionId);
    
    @Query("SELECT t FROM Transaction t WHERE t.externalReference = :externalReference")
    List<Transaction> findByExternalReference(@Param("externalReference") String externalReference);
    
    @Query("SELECT t FROM Transaction t WHERE t.externalSystem = :externalSystem ORDER BY t.transactionDate DESC")
    List<Transaction> findByExternalSystem(@Param("externalSystem") String externalSystem);
    
    @Query("SELECT t FROM Transaction t WHERE t.swiftMessageId = :swiftMessageId")
    List<Transaction> findBySwiftMessageId(@Param("swiftMessageId") String swiftMessageId);
    
    @Query("SELECT t FROM Transaction t WHERE t.isoMessageId = :isoMessageId")
    List<Transaction> findByIsoMessageId(@Param("isoMessageId") String isoMessageId);
    
    @Query("SELECT t FROM Transaction t WHERE t.reconciliationStatus = :reconciliationStatus ORDER BY t.transactionDate DESC")
    List<Transaction> findByReconciliationStatus(@Param("reconciliationStatus") String reconciliationStatus);
    
    @Query("SELECT t FROM Transaction t WHERE t.glPostingStatus = :glPostingStatus ORDER BY t.transactionDate DESC")
    List<Transaction> findByGlPostingStatus(@Param("glPostingStatus") String glPostingStatus);
    
    @Query("SELECT t FROM Transaction t WHERE t.scheduledDate IS NOT NULL AND t.scheduledDate <= :currentDate AND t.status = 'SCHEDULED' ORDER BY t.scheduledDate ASC")
    List<Transaction> findScheduledTransactionsForExecution(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.status IN :statuses AND t.retryCount < t.maxRetries ORDER BY t.updatedAt ASC")
    List<Transaction> findTransactionsForRetry(@Param("statuses") List<TransactionStatus> statuses);
    
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId AND t.amount = :amount AND t.transactionType = :transactionType AND t.status = :status ORDER BY t.transactionDate DESC")
    List<Transaction> findSimilarTransactions(@Param("accountId") UUID accountId, 
                                            @Param("amount") BigDecimal amount, 
                                            @Param("transactionType") TransactionType transactionType, 
                                            @Param("status") TransactionStatus status);
    
    // Aggregation queries
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.accountId = :accountId AND t.transactionType = :transactionType AND t.status = :status")
    BigDecimal sumAmountByAccountAndTypeAndStatus(@Param("accountId") UUID accountId, 
                                                 @Param("transactionType") TransactionType transactionType, 
                                                 @Param("status") TransactionStatus status);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.accountId = :accountId AND t.transactionDate BETWEEN :startDate AND :endDate")
    Long countTransactionsByAccountAndDateRange(@Param("accountId") UUID accountId, 
                                               @Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.accountId = :accountId ORDER BY t.transactionDate DESC")
    Page<Transaction> findByAccountIdPaged(@Param("accountId") UUID accountId, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.status = :status ORDER BY t.transactionDate DESC")
    Page<Transaction> findByStatusPaged(@Param("status") TransactionStatus status, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionType = :transactionType ORDER BY t.transactionDate DESC")
    Page<Transaction> findByTransactionTypePaged(@Param("transactionType") TransactionType transactionType, Pageable pageable);
    
    // Reconciliation queries
    @Query("SELECT t FROM Transaction t WHERE t.reconciliationStatus IS NULL OR t.reconciliationStatus = 'UNRECONCILED' ORDER BY t.transactionDate DESC")
    List<Transaction> findUnreconciledTransactions();
    
    @Query("SELECT t FROM Transaction t WHERE t.glPostingStatus IS NULL OR t.glPostingStatus = 'PENDING' ORDER BY t.transactionDate DESC")
    List<Transaction> findTransactionsPendingGlPosting();
}
