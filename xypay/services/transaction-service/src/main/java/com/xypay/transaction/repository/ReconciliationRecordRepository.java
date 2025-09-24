package com.xypay.transaction.repository;

import com.xypay.transaction.domain.ReconciliationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReconciliationRecordRepository extends JpaRepository<ReconciliationRecord, UUID> {
    
    List<ReconciliationRecord> findByTransactionId(UUID transactionId);
    
    List<ReconciliationRecord> findByReconciliationReference(String reconciliationReference);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.status = :status ORDER BY rr.reconciliationDate DESC")
    List<ReconciliationRecord> findByStatus(@Param("status") String status);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.externalReference = :externalReference")
    List<ReconciliationRecord> findByExternalReference(@Param("externalReference") String externalReference);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.externalSystem = :externalSystem ORDER BY rr.reconciliationDate DESC")
    List<ReconciliationRecord> findByExternalSystem(@Param("externalSystem") String externalSystem);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.reconciliationDate BETWEEN :startDate AND :endDate ORDER BY rr.reconciliationDate DESC")
    List<ReconciliationRecord> findByReconciliationDateRange(@Param("startDate") LocalDateTime startDate, 
                                                             @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.glPostingStatus = :glPostingStatus ORDER BY rr.reconciliationDate DESC")
    List<ReconciliationRecord> findByGlPostingStatus(@Param("glPostingStatus") String glPostingStatus);
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.varianceAmount IS NOT NULL AND rr.varianceAmount != 0 ORDER BY ABS(rr.varianceAmount) DESC")
    List<ReconciliationRecord> findVarianceRecords();
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.status = 'PENDING' ORDER BY rr.createdAt ASC")
    List<ReconciliationRecord> findPendingReconciliations();
    
    @Query("SELECT rr FROM ReconciliationRecord rr WHERE rr.status = 'DISPUTED' ORDER BY rr.reconciliationDate DESC")
    List<ReconciliationRecord> findDisputedRecords();
}
