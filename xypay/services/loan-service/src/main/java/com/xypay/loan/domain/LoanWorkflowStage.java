package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_workflow_stages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanWorkflowStage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "loan_application_id", nullable = false)
    private UUID loanApplicationId;

    @Column(name = "stage_name", nullable = false)
    private String stageName; // INITIAL_REVIEW, DOCUMENT_VERIFICATION, CREDIT_ASSESSMENT, 
                              // COLLATERAL_VALUATION, FINAL_APPROVAL, DISBURSEMENT

    @Column(name = "stage_status", nullable = false)
    private String stageStatus; // PENDING, IN_PROGRESS, COMPLETED, REJECTED, CANCELLED

    @Column(name = "assigned_to")
    private String assignedTo; // User ID or role

    @Column(name = "assigned_role")
    private String assignedRole; // LOAN_OFFICER, CREDIT_ANALYST, DOCUMENT_VERIFIER, etc.

    @Column(name = "priority")
    private String priority = "NORMAL"; // LOW, NORMAL, HIGH, URGENT

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "notes")
    private String notes;

    @Column(name = "decision")
    private String decision; // APPROVED, REJECTED, PENDING_MORE_INFO

    @Column(name = "decision_reason")
    private String decisionReason;

    @Column(name = "required_documents")
    private String requiredDocuments; // JSON array of document types

    @Column(name = "verified_documents")
    private String verifiedDocuments; // JSON array of verified document IDs

    @Column(name = "automated_decision")
    private Boolean automatedDecision = false;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "compliance_checks")
    private String complianceChecks; // JSON array of compliance check results

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (stageStatus == null) {
            stageStatus = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
