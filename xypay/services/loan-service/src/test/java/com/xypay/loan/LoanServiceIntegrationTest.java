package com.xypay.loan;

import com.xypay.loan.domain.Loan;
import com.xypay.loan.domain.LoanApplication;
import com.xypay.loan.domain.LoanProduct;
import com.xypay.loan.domain.LoanRepaymentSchedule;
import com.xypay.loan.dto.*;
import com.xypay.loan.repository.*;
import com.xypay.loan.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class LoanServiceIntegrationTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private LoanWorkflowService loanWorkflowService;

    @Autowired
    private LoanProductService loanProductService;

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    @Autowired
    private InterestCalculationService interestCalculationService;

    @Autowired
    private LoanRepaymentService loanRepaymentService;

    @Autowired
    private CreditBureauService creditBureauService;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanProductRepository loanProductRepository;

    @Autowired
    private LoanRepaymentScheduleRepository repaymentScheduleRepository;

    private UUID customerId;
    private UUID accountId;
    private LoanProduct testProduct;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        
        // Create test loan product
        LoanProductRequest productRequest = new LoanProductRequest();
        productRequest.setProductCode("TEST_PERSONAL_001");
        productRequest.setProductName("Test Personal Loan");
        productRequest.setProductDescription("Test personal loan product");
        productRequest.setLoanType("PERSONAL");
        productRequest.setInterestType("FIXED");
        productRequest.setInterestCalculationMethod("REDUCING_BALANCE");
        productRequest.setCompoundingFrequency("MONTHLY");
        productRequest.setMinInterestRate(new BigDecimal("0.08"));
        productRequest.setMaxInterestRate(new BigDecimal("0.20"));
        productRequest.setDefaultInterestRate(new BigDecimal("0.12"));
        productRequest.setMinLoanAmount(new BigDecimal("10000"));
        productRequest.setMaxLoanAmount(new BigDecimal("500000"));
        productRequest.setMinTenureMonths(6);
        productRequest.setMaxTenureMonths(60);
        productRequest.setRepaymentFrequency("MONTHLY");
        productRequest.setGracePeriodDays(7);
        productRequest.setLatePaymentFee(new BigDecimal("50"));
        productRequest.setLatePaymentFeeType("FIXED");
        productRequest.setEarlyPaymentPenalty(new BigDecimal("0.02"));
        productRequest.setEarlyPaymentPenaltyType("PERCENTAGE");
        productRequest.setProcessingFee(new BigDecimal("0.01"));
        productRequest.setProcessingFeeType("PERCENTAGE");
        productRequest.setRequiresCollateral(false);
        productRequest.setMinCreditScore(600);
        productRequest.setMaxCreditScore(850);
        productRequest.setMinMonthlyIncome(new BigDecimal("3000"));
        productRequest.setMaxDebtToIncomeRatio(new BigDecimal("0.4"));
        productRequest.setRiskCategory("MEDIUM");
        productRequest.setIsActive(true);
        productRequest.setIsDigitalOnly(false);
        productRequest.setRequiresGuarantor(false);
        productRequest.setMaxGuarantors(0);
        productRequest.setApprovalWorkflow("[\"INITIAL_REVIEW\",\"CREDIT_ASSESSMENT\",\"FINAL_APPROVAL\"]");
        productRequest.setRequiredDocuments("[\"ID_PROOF\",\"INCOME_PROOF\",\"BANK_STATEMENT\"]");
        productRequest.setTermsAndConditions("Test terms and conditions");
        productRequest.setCreatedBy("test");
        productRequest.setUpdatedBy("test");

        testProduct = loanProductService.createLoanProduct(productRequest);
    }

    @Test
    void testCompleteLoanWorkflow() {
        // 1. Submit loan application
        LoanApplicationRequest applicationRequest = new LoanApplicationRequest();
        applicationRequest.setCustomerId(customerId);
        applicationRequest.setAccountId(accountId);
        applicationRequest.setLoanType("PERSONAL");
        applicationRequest.setRequestedAmount(new BigDecimal("50000"));
        applicationRequest.setLoanTenureMonths(24);
        applicationRequest.setPurpose("Home improvement");
        applicationRequest.setMonthlyIncome(new BigDecimal("8000"));
        applicationRequest.setEmploymentStatus("EMPLOYED");
        applicationRequest.setEmployerName("Test Company");
        applicationRequest.setEmploymentDurationMonths(36);
        applicationRequest.setExistingLoans(BigDecimal.ZERO);
        applicationRequest.setExistingMonthlyPayments(BigDecimal.ZERO);
        applicationRequest.setDescription("Test loan application");

        LoanResponse applicationResponse = loanService.submitLoanApplication(applicationRequest);
        assertTrue(applicationResponse.isSuccess());
        assertNotNull(applicationResponse.getCustomerId());

        // 2. Initialize workflow
        loanWorkflowService.initializeLoanWorkflow(applicationResponse.getApplicationId(), testProduct.getProductCode());

        // 3. Check workflow stages
        List<com.xypay.loan.domain.LoanWorkflowStage> stages = loanWorkflowService.getWorkflowStages(applicationResponse.getApplicationId());
        assertFalse(stages.isEmpty());
        assertEquals("INITIAL_REVIEW", stages.get(0).getStageName());

        // 4. Process automated stages
        for (com.xypay.loan.domain.LoanWorkflowStage stage : stages) {
            if (stage.getAutomatedDecision()) {
                loanWorkflowService.processAutomatedStage(stage.getId());
            }
        }

        // 5. Check if workflow is complete
        boolean isComplete = loanWorkflowService.isWorkflowComplete(applicationResponse.getApplicationId());
        assertTrue(isComplete);

        // 6. Approve loan application
        LoanResponse approvalResponse = loanService.approveLoanApplication(applicationResponse.getApplicationId());
        assertTrue(approvalResponse.isSuccess());
        assertEquals("APPROVED", approvalResponse.getStatus());

        // 7. Disburse loan
        LoanResponse disbursementResponse = loanService.disburseLoan(approvalResponse.getLoanId());
        assertTrue(disbursementResponse.isSuccess());
        assertEquals("DISBURSED", disbursementResponse.getStatus());

        // 8. Generate repayment schedule
        Loan loan = loanService.getLoan(approvalResponse.getLoanId());
        List<LoanRepaymentSchedule> schedule = loanRepaymentService.generateRepaymentSchedule(loan);
        assertFalse(schedule.isEmpty());
        assertEquals(24, schedule.size());

        // 9. Process payment
        LoanRepaymentSchedule firstPayment = schedule.get(0);
        LoanRepaymentSchedule processedPayment = loanRepaymentService.processPayment(
            loan.getId(), firstPayment.getInstallmentNumber(), 
            firstPayment.getTotalAmount(), "BANK_TRANSFER");
        
        assertEquals("PAID", processedPayment.getPaymentStatus());
        assertNotNull(processedPayment.getPaidDate());
    }

    @Test
    void testCreditScoring() {
        CreditScoreRequest request = new CreditScoreRequest();
        request.setCustomerId(customerId);
        request.setMonthlyIncome(new BigDecimal("8000"));
        request.setExistingLoans(BigDecimal.ZERO);
        request.setExistingMonthlyPayments(BigDecimal.ZERO);
        request.setEmploymentStatus("EMPLOYED");
        request.setEmploymentDurationMonths(36);
        request.setEmployerName("Test Company");
        request.setRequestedLoanAmount(new BigDecimal("50000"));
        request.setRequestedLoanTenureMonths(24);
        request.setLoanType("PERSONAL");
        request.setPurpose("Home improvement");

        Map<String, Object> result = loanService.getCreditScoringService().calculateCreditScore(request);
        
        assertNotNull(result.get("creditScore"));
        assertNotNull(result.get("riskRating"));
        assertNotNull(result.get("recommended"));
        
        Integer creditScore = (Integer) result.get("creditScore");
        assertTrue(creditScore >= 300 && creditScore <= 850);
    }

    @Test
    void testRiskAssessment() {
        RiskAssessmentRequest request = new RiskAssessmentRequest();
        request.setCustomerId(customerId);
        request.setLoanAmount(new BigDecimal("50000"));
        request.setLoanType("PERSONAL");
        request.setMonthlyIncome(new BigDecimal("8000"));
        request.setExistingMonthlyPayments(BigDecimal.ZERO);
        request.setIndustry("TECHNOLOGY");
        request.setEmploymentDurationMonths(36);
        request.setEmploymentStatus("EMPLOYED");
        request.setEmployerName("Test Company");
        request.setPurpose("Home improvement");

        Map<String, Object> result = riskAssessmentService.assessRisk(request);
        
        assertNotNull(result.get("riskScore"));
        assertNotNull(result.get("riskLevel"));
        assertNotNull(result.get("approved"));
        
        Integer riskScore = (Integer) result.get("riskScore");
        assertTrue(riskScore >= 0 && riskScore <= 100);
    }

    @Test
    void testInterestCalculation() {
        BigDecimal principal = new BigDecimal("50000");
        BigDecimal rate = new BigDecimal("0.12");
        int months = 24;

        List<LoanRepaymentSchedule> schedule = interestCalculationService.generateRepaymentSchedule(
            createTestLoan(principal, rate, months));
        
        assertFalse(schedule.isEmpty());
        assertEquals(months, schedule.size());
        
        // Verify first payment
        LoanRepaymentSchedule firstPayment = schedule.get(0);
        assertNotNull(firstPayment.getPrincipalAmount());
        assertNotNull(firstPayment.getInterestAmount());
        assertNotNull(firstPayment.getTotalAmount());
        
        // Verify last payment
        LoanRepaymentSchedule lastPayment = schedule.get(schedule.size() - 1);
        assertTrue(lastPayment.getOutstandingPrincipal().compareTo(BigDecimal.ZERO) <= 0);
    }

    @Test
    void testCreditBureauIntegration() {
        Map<String, Object> creditReport = creditBureauService.getCreditReport(customerId);
        
        assertNotNull(creditReport.get("creditScore"));
        assertNotNull(creditReport.get("bureau"));
        assertNotNull(creditReport.get("hasDelinquencies"));
        assertNotNull(creditReport.get("hasBankruptcies"));
        
        Integer creditScore = (Integer) creditReport.get("creditScore");
        assertTrue(creditScore >= 300 && creditScore <= 850);
    }

    @Test
    void testLoanProductManagement() {
        // Test product creation
        assertNotNull(testProduct);
        assertEquals("TEST_PERSONAL_001", testProduct.getProductCode());
        assertEquals("PERSONAL", testProduct.getLoanType());
        assertTrue(testProduct.getIsActive());

        // Test product retrieval
        LoanProduct retrievedProduct = loanProductService.getLoanProductByCode("TEST_PERSONAL_001");
        assertNotNull(retrievedProduct);
        assertEquals(testProduct.getId(), retrievedProduct.getId());

        // Test eligible products
        List<LoanProduct> eligibleProducts = loanProductService.getEligibleProducts(
            "PERSONAL", "50000", "700");
        assertFalse(eligibleProducts.isEmpty());
        assertTrue(eligibleProducts.contains(testProduct));
    }

    @Test
    void testRepaymentScheduleManagement() {
        Loan loan = createTestLoan(new BigDecimal("50000"), new BigDecimal("0.12"), 24);
        loan = loanRepository.save(loan);

        // Generate repayment schedule
        List<LoanRepaymentSchedule> schedule = loanRepaymentService.generateRepaymentSchedule(loan);
        assertFalse(schedule.isEmpty());
        assertEquals(24, schedule.size());

        // Test payment processing
        LoanRepaymentSchedule firstPayment = schedule.get(0);
        LoanRepaymentSchedule processedPayment = loanRepaymentService.processPayment(
            loan.getId(), firstPayment.getInstallmentNumber(),
            firstPayment.getTotalAmount(), "BANK_TRANSFER");

        assertEquals("PAID", processedPayment.getPaymentStatus());
        assertNotNull(processedPayment.getPaidDate());

        // Test payment history
        List<LoanRepaymentSchedule> history = loanRepaymentService.getPaymentHistory(loan.getId());
        assertEquals(1, history.size());
        assertEquals(processedPayment.getId(), history.get(0).getId());

        // Test outstanding amount calculation
        BigDecimal outstandingAmount = loanRepaymentService.getTotalOutstandingAmount(loan.getId());
        assertTrue(outstandingAmount.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void testLatePaymentFeeCalculation() {
        Loan loan = createTestLoan(new BigDecimal("50000"), new BigDecimal("0.12"), 24);
        loan = loanRepository.save(loan);

        List<LoanRepaymentSchedule> schedule = loanRepaymentService.generateRepaymentSchedule(loan);
        LoanRepaymentSchedule firstPayment = schedule.get(0);
        
        // Set payment as overdue
        firstPayment.setPaymentStatus("OVERDUE");
        firstPayment.setDueDate(LocalDate.now().minusDays(30));
        repaymentScheduleRepository.save(firstPayment);

        BigDecimal lateFee = loanRepaymentService.calculateLatePaymentFee(
            loan.getId(), firstPayment.getInstallmentNumber());
        
        assertTrue(lateFee.compareTo(BigDecimal.ZERO) > 0);
    }

    private Loan createTestLoan(BigDecimal principal, BigDecimal rate, int months) {
        Loan loan = new Loan();
        loan.setCustomerId(customerId);
        loan.setAccountId(accountId);
        loan.setLoanType("PERSONAL");
        loan.setLoanAmount(principal);
        loan.setApprovedAmount(principal);
        loan.setInterestRate(rate);
        loan.setLoanTenureMonths(months);
        loan.setStatus("APPROVED");
        loan.setApplicationDate(LocalDate.now());
        loan.setApprovalDate(LocalDate.now());
        loan.setLoanReference("TEST_LOAN_" + System.currentTimeMillis());
        loan.setPurpose("Test loan");
        return loan;
    }
}
