package com.xypay.transaction.repository;

import com.xypay.transaction.domain.StandingInstruction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface StandingInstructionRepository extends JpaRepository<StandingInstruction, UUID> {
    
    List<StandingInstruction> findByAccountIdOrderByNextExecutionDateAsc(UUID accountId);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.status = 'ACTIVE' AND si.nextExecutionDate <= :currentDate ORDER BY si.nextExecutionDate ASC")
    List<StandingInstruction> findActiveInstructionsForExecution(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.accountId = :accountId AND si.status = 'ACTIVE' ORDER BY si.nextExecutionDate ASC")
    List<StandingInstruction> findActiveInstructionsByAccount(@Param("accountId") UUID accountId);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.status = :status ORDER BY si.nextExecutionDate ASC")
    List<StandingInstruction> findByStatus(@Param("status") String status);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.accountId = :accountId AND si.status = :status ORDER BY si.nextExecutionDate ASC")
    List<StandingInstruction> findByAccountIdAndStatus(@Param("accountId") UUID accountId, @Param("status") String status);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.endDate IS NOT NULL AND si.endDate <= :currentDate")
    List<StandingInstruction> findExpiredInstructions(@Param("currentDate") LocalDateTime currentDate);
    
    @Query("SELECT si FROM StandingInstruction si WHERE si.maxExecutions IS NOT NULL AND si.executionCount >= si.maxExecutions")
    List<StandingInstruction> findCompletedInstructions();
}
