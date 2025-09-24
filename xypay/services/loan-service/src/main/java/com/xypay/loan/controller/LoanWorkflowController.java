package com.xypay.loan.controller;

import com.xypay.loan.domain.LoanWorkflowStage;
import com.xypay.loan.service.LoanWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-workflow")
@CrossOrigin(origins = "*")
public class LoanWorkflowController {

    @Autowired
    private LoanWorkflowService loanWorkflowService;

    @PostMapping("/applications/{applicationId}/initialize")
    public ResponseEntity<?> initializeWorkflow(@PathVariable UUID applicationId, 
                                              @RequestParam String productCode) {
        try {
            loanWorkflowService.initializeLoanWorkflow(applicationId, productCode);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Workflow initialized successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/applications/{applicationId}/stages")
    public ResponseEntity<?> getWorkflowStages(@PathVariable UUID applicationId) {
        try {
            List<LoanWorkflowStage> stages = loanWorkflowService.getWorkflowStages(applicationId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "stages", stages
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/applications/{applicationId}/current-stage")
    public ResponseEntity<?> getCurrentStage(@PathVariable UUID applicationId) {
        try {
            LoanWorkflowStage currentStage = loanWorkflowService.getCurrentStage(applicationId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "currentStage", currentStage
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PutMapping("/stages/{stageId}/status")
    public ResponseEntity<?> updateStageStatus(@PathVariable UUID stageId,
                                             @RequestParam String status,
                                             @RequestParam(required = false) String notes,
                                             @RequestParam(required = false) String decision) {
        try {
            LoanWorkflowStage stage = loanWorkflowService.updateStageStatus(stageId, status, notes, decision);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "stage", stage
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/stages/{stageId}/process-automated")
    public ResponseEntity<?> processAutomatedStage(@PathVariable UUID stageId) {
        try {
            LoanWorkflowStage stage = loanWorkflowService.processAutomatedStage(stageId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "stage", stage
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/applications/{applicationId}/is-complete")
    public ResponseEntity<?> isWorkflowComplete(@PathVariable UUID applicationId) {
        try {
            boolean isComplete = loanWorkflowService.isWorkflowComplete(applicationId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "isComplete", isComplete
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "service", "loan-workflow-service",
            "status", "UP",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
