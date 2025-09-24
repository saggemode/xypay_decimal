package com.xypay.loan.service;

import com.xypay.loan.domain.*;
import com.xypay.loan.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanWorkflowService {

    @Autowired
    private LoanWorkflowStageRepository workflowStageRepository;

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanDocumentRepository loanDocumentRepository;

    @Autowired
    private LoanProductRepository loanProductRepository;

    @Autowired
    private CreditScoringService creditScoringService;

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    public LoanWorkflowStage createWorkflowStage(UUID applicationId, String stageName, String assignedRole) {
        LoanWorkflowStage stage = new LoanWorkflowStage();
        stage.setLoanApplicationId(applicationId);
        stage.setStageName(stageName);
        stage.setAssignedRole(assignedRole);
        stage.setStageStatus("PENDING");
        stage.setPriority("NORMAL");
        stage.setDueDate(LocalDateTime.now().plusDays(getStageDueDays(stageName)));
        
        return workflowStageRepository.save(stage);
    }

    public void initializeLoanWorkflow(UUID applicationId, String productCode) {
        LoanProduct product = loanProductRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Loan product not found"));

        // Parse approval workflow from product configuration
        List<String> workflowStages = parseWorkflowStages(product.getApprovalWorkflow());
        
        for (String stageName : workflowStages) {
            String assignedRole = getDefaultRoleForStage(stageName);
            createWorkflowStage(applicationId, stageName, assignedRole);
        }
    }

    public LoanWorkflowStage updateStageStatus(UUID stageId, String status, String notes, String decision) {
        LoanWorkflowStage stage = workflowStageRepository.findById(stageId)
                .orElseThrow(() -> new RuntimeException("Workflow stage not found"));

        stage.setStageStatus(status);
        stage.setNotes(notes);
        stage.setDecision(decision);
        stage.setCompletedAt(LocalDateTime.now());

        if ("COMPLETED".equals(status)) {
            // Trigger next stage or complete workflow
            triggerNextStage(stage.getLoanApplicationId(), stage.getStageName());
        }

        return workflowStageRepository.save(stage);
    }

    public List<LoanWorkflowStage> getWorkflowStages(UUID applicationId) {
        return workflowStageRepository.findByLoanApplicationIdOrderByCreatedAtAsc(applicationId);
    }

    public LoanWorkflowStage getCurrentStage(UUID applicationId) {
        return workflowStageRepository.findByLoanApplicationIdAndStageStatusIn(
                applicationId, Arrays.asList("PENDING", "IN_PROGRESS"))
                .stream()
                .findFirst()
                .orElse(null);
    }

    public boolean isWorkflowComplete(UUID applicationId) {
        List<LoanWorkflowStage> stages = getWorkflowStages(applicationId);
        return stages.stream().allMatch(stage -> "COMPLETED".equals(stage.getStageStatus()));
    }

    public LoanWorkflowStage processAutomatedStage(UUID stageId) {
        LoanWorkflowStage stage = workflowStageRepository.findById(stageId)
                .orElseThrow(() -> new RuntimeException("Workflow stage not found"));

        if (!stage.getAutomatedDecision()) {
            throw new RuntimeException("Stage is not configured for automated processing");
        }

        String decision = processAutomatedDecision(stage);
        return updateStageStatus(stageId, "COMPLETED", "Automated decision", decision);
    }

    private void triggerNextStage(UUID applicationId, String completedStageName) {
        List<LoanWorkflowStage> stages = getWorkflowStages(applicationId);
        String nextStage = getNextStage(completedStageName, stages);
        
        if (nextStage != null) {
            LoanWorkflowStage nextStageEntity = stages.stream()
                    .filter(s -> nextStage.equals(s.getStageName()))
                    .findFirst()
                    .orElse(null);
            
            if (nextStageEntity != null && "PENDING".equals(nextStageEntity.getStageStatus())) {
                nextStageEntity.setStageStatus("IN_PROGRESS");
                nextStageEntity.setStartedAt(LocalDateTime.now());
                workflowStageRepository.save(nextStageEntity);
            }
        }
    }

    private String processAutomatedDecision(LoanWorkflowStage stage) {
        LoanApplication application = loanApplicationRepository.findById(stage.getLoanApplicationId())
                .orElseThrow(() -> new RuntimeException("Loan application not found"));

        switch (stage.getStageName()) {
            case "INITIAL_REVIEW":
                return processInitialReview(application);
            case "CREDIT_ASSESSMENT":
                return processCreditAssessment(application);
            case "RISK_ASSESSMENT":
                return processRiskAssessment(application);
            default:
                return "PENDING_MORE_INFO";
        }
    }

    private String processInitialReview(LoanApplication application) {
        // Basic validation checks
        if (application.getRequestedAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "REJECTED";
        }
        if (application.getLoanTenureMonths() <= 0) {
            return "REJECTED";
        }
        if (application.getMonthlyIncome().compareTo(BigDecimal.ZERO) <= 0) {
            return "REJECTED";
        }
        return "APPROVED";
    }

    private String processCreditAssessment(LoanApplication application) {
        CreditScoreRequest request = createCreditScoreRequest(application);
        Map<String, Object> creditResult = creditScoringService.calculateCreditScore(request);
        
        Integer creditScore = (Integer) creditResult.get("creditScore");
        Boolean recommended = (Boolean) creditResult.get("recommended");
        
        if (recommended && creditScore >= 650) {
            return "APPROVED";
        } else if (creditScore < 500) {
            return "REJECTED";
        } else {
            return "PENDING_MORE_INFO";
        }
    }

    private String processRiskAssessment(LoanApplication application) {
        RiskAssessmentRequest request = new RiskAssessmentRequest();
        request.setCustomerId(application.getCustomerId());
        request.setLoanAmount(application.getRequestedAmount());
        request.setLoanType(application.getLoanType());
        request.setMonthlyIncome(application.getMonthlyIncome());
        
        Map<String, Object> riskResult = riskAssessmentService.assessRisk(request);
        String riskLevel = (String) riskResult.get("riskLevel");
        
        if ("LOW".equals(riskLevel) || "MEDIUM".equals(riskLevel)) {
            return "APPROVED";
        } else {
            return "REJECTED";
        }
    }

    private CreditScoreRequest createCreditScoreRequest(LoanApplication application) {
        CreditScoreRequest request = new CreditScoreRequest();
        request.setCustomerId(application.getCustomerId());
        request.setMonthlyIncome(application.getMonthlyIncome());
        request.setExistingLoans(application.getExistingLoans());
        request.setExistingMonthlyPayments(application.getExistingMonthlyPayments());
        request.setEmploymentStatus(application.getEmploymentStatus());
        request.setEmploymentDurationMonths(application.getEmploymentDurationMonths());
        request.setEmployerName(application.getEmployerName());
        request.setRequestedLoanAmount(application.getRequestedAmount());
        request.setRequestedLoanTenureMonths(application.getLoanTenureMonths());
        request.setLoanType(application.getLoanType());
        request.setPurpose(application.getPurpose());
        return request;
    }

    private List<String> parseWorkflowStages(String workflowConfig) {
        // Parse JSON workflow configuration
        // For now, return default workflow stages
        return Arrays.asList(
            "INITIAL_REVIEW",
            "DOCUMENT_VERIFICATION", 
            "CREDIT_ASSESSMENT",
            "RISK_ASSESSMENT",
            "FINAL_APPROVAL",
            "DISBURSEMENT"
        );
    }

    private String getDefaultRoleForStage(String stageName) {
        switch (stageName) {
            case "INITIAL_REVIEW":
                return "LOAN_OFFICER";
            case "DOCUMENT_VERIFICATION":
                return "DOCUMENT_VERIFIER";
            case "CREDIT_ASSESSMENT":
                return "CREDIT_ANALYST";
            case "RISK_ASSESSMENT":
                return "RISK_ANALYST";
            case "FINAL_APPROVAL":
                return "LOAN_MANAGER";
            case "DISBURSEMENT":
                return "TREASURY_OFFICER";
            default:
                return "LOAN_OFFICER";
        }
    }

    private int getStageDueDays(String stageName) {
        switch (stageName) {
            case "INITIAL_REVIEW":
                return 1;
            case "DOCUMENT_VERIFICATION":
                return 3;
            case "CREDIT_ASSESSMENT":
                return 2;
            case "RISK_ASSESSMENT":
                return 2;
            case "FINAL_APPROVAL":
                return 1;
            case "DISBURSEMENT":
                return 1;
            default:
                return 2;
        }
    }

    private String getNextStage(String currentStage, List<LoanWorkflowStage> stages) {
        List<String> stageOrder = Arrays.asList(
            "INITIAL_REVIEW",
            "DOCUMENT_VERIFICATION", 
            "CREDIT_ASSESSMENT",
            "RISK_ASSESSMENT",
            "FINAL_APPROVAL",
            "DISBURSEMENT"
        );
        
        int currentIndex = stageOrder.indexOf(currentStage);
        if (currentIndex >= 0 && currentIndex < stageOrder.size() - 1) {
            return stageOrder.get(currentIndex + 1);
        }
        return null;
    }
}
