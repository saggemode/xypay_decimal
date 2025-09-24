package com.xypay.loan.service;

import com.xypay.loan.domain.Loan;
import com.xypay.loan.domain.LoanApplication;
import com.xypay.loan.domain.LoanPayment;
import com.xypay.loan.dto.*;
import com.xypay.loan.repository.LoanRepository;
import com.xypay.loan.repository.LoanApplicationRepository;
import com.xypay.loan.repository.LoanPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanPaymentRepository loanPaymentRepository;

    @Autowired
    private CreditScoringService creditScoringService;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public LoanResponse submitLoanApplication(LoanApplicationRequest request) {
        try {
            // Calculate credit score
            CreditScoreRequest creditRequest = new CreditScoreRequest();
            creditRequest.setCustomerId(request.getCustomerId());
            creditRequest.setMonthlyIncome(request.getMonthlyIncome());
            creditRequest.setExistingLoans(request.getExistingLoans());
            creditRequest.setExistingMonthlyPayments(request.getExistingMonthlyPayments());
            creditRequest.setEmploymentStatus(request.getEmploymentStatus());
            creditRequest.setEmploymentDurationMonths(request.getEmploymentDurationMonths());
            creditRequest.setEmployerName(request.getEmployerName());
            creditRequest.setRequestedLoanAmount(request.getRequestedAmount());
            creditRequest.setRequestedLoanTenureMonths(request.getLoanTenureMonths());
            creditRequest.setLoanType(request.getLoanType());
            creditRequest.setPurpose(request.getPurpose());

            Map<String, Object> creditScoreResult = creditScoringService.calculateCreditScore(creditRequest);
            Integer creditScore = (Integer) creditScoreResult.get("creditScore");
            String riskRating = (String) creditScoreResult.get("riskRating");
            Boolean recommended = (Boolean) creditScoreResult.get("recommended");

            // Create loan application
            LoanApplication application = new LoanApplication();
            application.setCustomerId(request.getCustomerId());
            application.setAccountId(request.getAccountId());
            application.setLoanType(request.getLoanType());
            application.setRequestedAmount(request.getRequestedAmount());
            application.setLoanTenureMonths(request.getLoanTenureMonths());
            application.setPurpose(request.getPurpose());
            application.setMonthlyIncome(request.getMonthlyIncome());
            application.setEmploymentStatus(request.getEmploymentStatus());
            application.setEmployerName(request.getEmployerName());
            application.setEmploymentDurationMonths(request.getEmploymentDurationMonths());
            application.setExistingLoans(request.getExistingLoans());
            application.setExistingMonthlyPayments(request.getExistingMonthlyPayments());
            application.setCreditScore(creditScore);
            application.setStatus("SUBMITTED");
            application.setApplicationDate(LocalDate.now());
            application.setApplicationReference(generateApplicationReference());

            application = loanApplicationRepository.save(application);

            // Auto-approve if credit score is high enough
            if (recommended && creditScore >= 650) {
                return approveLoanApplication(application.getId());
            }

            // Publish application submitted event
            publishLoanEvent("LOAN_APPLICATION_SUBMITTED", application);

            return createLoanResponseFromApplication(application, true, "Loan application submitted successfully");

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public LoanResponse approveLoanApplication(UUID applicationId) {
        try {
            LoanApplication application = loanApplicationRepository.findById(applicationId)
                    .orElseThrow(() -> new RuntimeException("Loan application not found"));

            if (!"SUBMITTED".equals(application.getStatus())) {
                throw new RuntimeException("Application is not in submitted status");
            }

            // Calculate approved amount and interest rate
            BigDecimal approvedAmount = application.getRequestedAmount();
            BigDecimal interestRate = calculateInterestRate(application.getLoanType(), application.getCreditScore());

            // Update application
            application.setStatus("APPROVED");
            application.setApprovedAmount(approvedAmount);
            application.setApprovedInterestRate(interestRate);
            application.setDecisionDate(LocalDate.now());
            application.setReviewDate(LocalDate.now());

            application = loanApplicationRepository.save(application);

            // Create loan
            Loan loan = createLoanFromApplication(application);
            loan = loanRepository.save(loan);

            // Generate payment schedule
            generatePaymentSchedule(loan);

            // Publish loan approved event
            publishLoanEvent("LOAN_APPROVED", loan);

            return createLoanResponse(loan, true, "Loan approved successfully");

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public LoanResponse rejectLoanApplication(UUID applicationId, String reason) {
        try {
            LoanApplication application = loanApplicationRepository.findById(applicationId)
                    .orElseThrow(() -> new RuntimeException("Loan application not found"));

            application.setStatus("REJECTED");
            application.setRejectionReason(reason);
            application.setDecisionDate(LocalDate.now());
            application.setReviewDate(LocalDate.now());

            application = loanApplicationRepository.save(application);

            // Publish loan rejected event
            publishLoanEvent("LOAN_REJECTED", application);

            return createLoanResponseFromApplication(application, false, "Loan application rejected: " + reason);

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public LoanResponse disburseLoan(UUID loanId) {
        try {
            Loan loan = loanRepository.findById(loanId)
                    .orElseThrow(() -> new RuntimeException("Loan not found"));

            if (!"APPROVED".equals(loan.getStatus())) {
                throw new RuntimeException("Loan is not approved for disbursement");
            }

            loan.setStatus("DISBURSED");
            loan.setDisbursementDate(LocalDate.now());
            loan.setOutstandingPrincipal(loan.getApprovedAmount());
            loan.setOutstandingInterest(BigDecimal.ZERO);

            loan = loanRepository.save(loan);

            // Publish loan disbursed event
            publishLoanEvent("LOAN_DISBURSED", loan);

            return createLoanResponse(loan, true, "Loan disbursed successfully");

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public LoanResponse processLoanPayment(LoanPaymentRequest request) {
        try {
            Loan loan = loanRepository.findById(request.getLoanId())
                    .orElseThrow(() -> new RuntimeException("Loan not found"));

            if (!"ACTIVE".equals(loan.getStatus())) {
                throw new RuntimeException("Loan is not active");
            }

            // Create payment record
            LoanPayment payment = new LoanPayment();
            payment.setLoanId(request.getLoanId());
            payment.setCustomerId(request.getCustomerId());
            payment.setAccountId(request.getAccountId());
            payment.setPaymentAmount(request.getPaymentAmount());
            payment.setPaymentType("REGULAR");
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setDueDate(request.getDueDate());
            payment.setStatus("PENDING");
            payment.setPaymentReference(generatePaymentReference());
            payment.setDescription(request.getDescription());
            payment.setExternalReference(request.getExternalReference());

            // Calculate principal and interest components
            calculatePaymentComponents(payment, loan);

            payment = loanPaymentRepository.save(payment);

            // Process payment
            payment.setStatus("COMPLETED");
            payment.setPaymentDate(LocalDate.now());
            payment.setProcessedDate(LocalDateTime.now());

            // Update loan balances
            updateLoanBalances(loan, payment);

            payment = loanPaymentRepository.save(payment);
            loan = loanRepository.save(loan);

            // Publish payment processed event
            publishLoanEvent("LOAN_PAYMENT_PROCESSED", payment);

            return createLoanResponse(loan, true, "Payment processed successfully");

        } catch (Exception e) {
            return createErrorResponse(e.getMessage());
        }
    }

    public Loan getLoan(UUID loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    public List<Loan> getCustomerLoans(UUID customerId) {
        return loanRepository.findByCustomerIdOrderByApplicationDateDesc(customerId);
    }

    public List<LoanPayment> getLoanPayments(UUID loanId) {
        return loanPaymentRepository.findByLoanIdOrderByDueDateDesc(loanId);
    }

    private Loan createLoanFromApplication(LoanApplication application) {
        Loan loan = new Loan();
        loan.setCustomerId(application.getCustomerId());
        loan.setAccountId(application.getAccountId());
        loan.setLoanType(application.getLoanType());
        loan.setLoanAmount(application.getRequestedAmount());
        loan.setApprovedAmount(application.getApprovedAmount());
        loan.setInterestRate(application.getApprovedInterestRate());
        loan.setLoanTenureMonths(application.getLoanTenureMonths());
        loan.setCreditScore(application.getCreditScore());
        loan.setStatus("APPROVED");
        loan.setApplicationDate(application.getApplicationDate());
        loan.setApprovalDate(application.getDecisionDate());
        loan.setLoanReference(generateLoanReference());
        loan.setPurpose(application.getPurpose());

        // Calculate loan terms
        calculateLoanTerms(loan);

        return loan;
    }

    private void calculateLoanTerms(Loan loan) {
        BigDecimal principal = loan.getApprovedAmount();
        BigDecimal rate = loan.getInterestRate();
        int months = loan.getLoanTenureMonths();

        // Calculate monthly payment using PMT formula
        BigDecimal monthlyRate = rate.divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        BigDecimal monthlyPayment = principal.multiply(monthlyRate)
                .multiply(BigDecimal.ONE.add(monthlyRate).pow(months))
                .divide(BigDecimal.ONE.add(monthlyRate).pow(months).subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);

        loan.setMonthlyPayment(monthlyPayment);
        loan.setTotalAmount(monthlyPayment.multiply(new BigDecimal(months)));
        loan.setTotalInterest(loan.getTotalAmount().subtract(principal));

        // Set maturity date
        loan.setMaturityDate(loan.getApprovalDate().plusMonths(months));
        loan.setNextPaymentDate(loan.getApprovalDate().plusMonths(1));
    }

    private void generatePaymentSchedule(Loan loan) {
        BigDecimal monthlyPayment = loan.getMonthlyPayment();
        BigDecimal remainingPrincipal = loan.getApprovedAmount();
        BigDecimal monthlyRate = loan.getInterestRate().divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);

        for (int i = 1; i <= loan.getLoanTenureMonths(); i++) {
            LoanPayment payment = new LoanPayment();
            payment.setLoanId(loan.getId());
            payment.setCustomerId(loan.getCustomerId());
            payment.setAccountId(loan.getAccountId());
            payment.setPaymentAmount(monthlyPayment);
            payment.setPaymentType("REGULAR");
            payment.setStatus("PENDING");
            payment.setDueDate(loan.getApprovalDate().plusMonths(i));
            payment.setPaymentReference(generatePaymentReference());

            // Calculate principal and interest components
            BigDecimal interestComponent = remainingPrincipal.multiply(monthlyRate);
            BigDecimal principalComponent = monthlyPayment.subtract(interestComponent);

            payment.setInterestAmount(interestComponent);
            payment.setPrincipalAmount(principalComponent);

            loanPaymentRepository.save(payment);

            remainingPrincipal = remainingPrincipal.subtract(principalComponent);
        }
    }

    private void calculatePaymentComponents(LoanPayment payment, Loan loan) {
        BigDecimal monthlyRate = loan.getInterestRate().divide(new BigDecimal("12"), 6, RoundingMode.HALF_UP);
        BigDecimal interestComponent = loan.getOutstandingPrincipal().multiply(monthlyRate);
        BigDecimal principalComponent = payment.getPaymentAmount().subtract(interestComponent);

        payment.setInterestAmount(interestComponent);
        payment.setPrincipalAmount(principalComponent);
    }

    private void updateLoanBalances(Loan loan, LoanPayment payment) {
        loan.setOutstandingPrincipal(loan.getOutstandingPrincipal().subtract(payment.getPrincipalAmount()));
        loan.setOutstandingInterest(loan.getOutstandingInterest().subtract(payment.getInterestAmount()));
        loan.setLastPaymentDate(payment.getPaymentDate());

        // Update next payment date
        if (loan.getOutstandingPrincipal().compareTo(BigDecimal.ZERO) > 0) {
            loan.setNextPaymentDate(loan.getNextPaymentDate().plusMonths(1));
        } else {
            loan.setStatus("COMPLETED");
            loan.setNextPaymentDate(null);
        }
    }

    private BigDecimal calculateInterestRate(String loanType, Integer creditScore) {
        BigDecimal baseRate = getBaseInterestRate(loanType);

        if (creditScore >= 750) {
            return baseRate.subtract(new BigDecimal("0.02"));
        } else if (creditScore >= 650) {
            return baseRate;
        } else {
            return baseRate.add(new BigDecimal("0.03"));
        }
    }

    private BigDecimal getBaseInterestRate(String loanType) {
        switch (loanType) {
            case "PERSONAL":
                return new BigDecimal("0.15");
            case "BUSINESS":
                return new BigDecimal("0.12");
            case "MORTGAGE":
                return new BigDecimal("0.08");
            case "AUTO":
                return new BigDecimal("0.10");
            default:
                return new BigDecimal("0.15");
        }
    }

    private String generateApplicationReference() {
        return "APP_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String generateLoanReference() {
        return "LOAN_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String generatePaymentReference() {
        return "PAY_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private LoanResponse createLoanResponse(Loan loan, boolean success, String message) {
        LoanResponse response = new LoanResponse();
        response.setLoanId(loan.getId());
        response.setLoanReference(loan.getLoanReference());
        response.setCustomerId(loan.getCustomerId());
        response.setAccountId(loan.getAccountId());
        response.setLoanType(loan.getLoanType());
        response.setLoanAmount(loan.getLoanAmount());
        response.setApprovedAmount(loan.getApprovedAmount());
        response.setInterestRate(loan.getInterestRate());
        response.setLoanTenureMonths(loan.getLoanTenureMonths());
        response.setMonthlyPayment(loan.getMonthlyPayment());
        response.setTotalInterest(loan.getTotalInterest());
        response.setTotalAmount(loan.getTotalAmount());
        response.setOutstandingPrincipal(loan.getOutstandingPrincipal());
        response.setOutstandingInterest(loan.getOutstandingInterest());
        response.setStatus(loan.getStatus());
        response.setApplicationDate(loan.getApplicationDate());
        response.setApprovalDate(loan.getApprovalDate());
        response.setDisbursementDate(loan.getDisbursementDate());
        response.setMaturityDate(loan.getMaturityDate());
        response.setNextPaymentDate(loan.getNextPaymentDate());
        response.setLastPaymentDate(loan.getLastPaymentDate());
        response.setCreditScore(loan.getCreditScore());
        response.setRiskRating(loan.getRiskRating());
        response.setPurpose(loan.getPurpose());
        response.setCreatedAt(loan.getCreatedAt());
        response.setUpdatedAt(loan.getUpdatedAt());
        response.setSuccess(success);
        response.setMessage(message);

        return response;
    }

    private LoanResponse createLoanResponseFromApplication(LoanApplication application, boolean success, String message) {
        LoanResponse response = new LoanResponse();
        response.setCustomerId(application.getCustomerId());
        response.setAccountId(application.getAccountId());
        response.setLoanType(application.getLoanType());
        response.setLoanAmount(application.getRequestedAmount());
        response.setApprovedAmount(application.getApprovedAmount());
        response.setInterestRate(application.getApprovedInterestRate());
        response.setLoanTenureMonths(application.getLoanTenureMonths());
        response.setCreditScore(application.getCreditScore());
        response.setStatus(application.getStatus());
        response.setApplicationDate(application.getApplicationDate());
        response.setApprovalDate(application.getDecisionDate());
        response.setPurpose(application.getPurpose());
        response.setCreatedAt(application.getCreatedAt());
        response.setUpdatedAt(application.getUpdatedAt());
        response.setSuccess(success);
        response.setMessage(message);

        return response;
    }

    private LoanResponse createErrorResponse(String errorMessage) {
        LoanResponse response = new LoanResponse();
        response.setSuccess(false);
        response.setStatus("ERROR");
        response.setMessage(errorMessage);
        response.setErrorMessage(errorMessage);
        return response;
    }

    private void publishLoanEvent(String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("data", data);
            event.put("timestamp", LocalDateTime.now());
            event.put("source", "loan-service");

            kafkaTemplate.send("loan-events", event);
        } catch (Exception e) {
            System.err.println("Failed to publish loan event: " + e.getMessage());
        }
    }
}
