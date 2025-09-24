package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanWorkflowStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LoanWorkflowStageRepository extends JpaRepository<LoanWorkflowStage, UUID> {

    List<LoanWorkflowStage> findByLoanApplicationIdOrderByCreatedAtAsc(UUID loanApplicationId);

    List<LoanWorkflowStage> findByLoanApplicationIdAndStageStatusIn(UUID loanApplicationId, List<String> statuses);

    List<LoanWorkflowStage> findByAssignedRoleAndStageStatus(String assignedRole, String stageStatus);

    List<LoanWorkflowStage> findByAssignedToAndStageStatus(String assignedTo, String stageStatus);

    @Query("SELECT s FROM LoanWorkflowStage s WHERE s.loanApplicationId = :applicationId AND s.stageStatus = 'PENDING' ORDER BY s.createdAt ASC")
    List<LoanWorkflowStage> findPendingStagesByApplicationId(@Param("applicationId") UUID applicationId);

    @Query("SELECT s FROM LoanWorkflowStage s WHERE s.loanApplicationId = :applicationId AND s.stageStatus = 'IN_PROGRESS'")
    LoanWorkflowStage findCurrentStageByApplicationId(@Param("applicationId") UUID applicationId);

    @Query("SELECT s FROM LoanWorkflowStage s WHERE s.dueDate < :currentTime AND s.stageStatus IN ('PENDING', 'IN_PROGRESS')")
    List<LoanWorkflowStage> findOverdueStages(@Param("currentTime") java.time.LocalDateTime currentTime);

    @Query("SELECT s FROM LoanWorkflowStage s WHERE s.assignedRole = :role AND s.stageStatus = :status AND s.priority = :priority ORDER BY s.dueDate ASC")
    List<LoanWorkflowStage> findByRoleStatusAndPriority(@Param("role") String role, @Param("status") String status, @Param("priority") String priority);

    Long countByLoanApplicationIdAndStageStatus(UUID loanApplicationId, String stageStatus);

    @Query("SELECT COUNT(s) FROM LoanWorkflowStage s WHERE s.loanApplicationId = :applicationId AND s.stageStatus = 'COMPLETED'")
    Long countCompletedStagesByApplicationId(@Param("applicationId") UUID applicationId);
}
