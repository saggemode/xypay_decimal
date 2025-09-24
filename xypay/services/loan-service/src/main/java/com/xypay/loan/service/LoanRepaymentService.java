package com.xypay.loan.service;

import com.xypay.loan.domain.Loan;
import com.xypay.loan.domain.LoanRepaymentSchedule;
import com.xypay.loan.repository.LoanRepository;
import com.xypay.loan.repository.LoanRepaymentScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LoanRepaymentService {

    @Autowired
    private LoanRepaymentScheduleRepository repaymentScheduleRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private InterestCalculationService interestCalculationService;

    public List<LoanRepaymentSchedule> generateRepaymentSchedule(Loan loan) {
        // Delete existing schedule if any
        List<LoanRepaymentSchedule> existingSchedule = repaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loan.getId());
        repaymentScheduleRepository.deleteAll(existingSchedule);

        // Generate new schedule
        List<LoanRepaymentSchedule> schedule = interestCalculationService.generateRepaymentSchedule(loan);
        
        // Save schedule
        return repaymentScheduleRepository.saveAll(schedule);
    }

    public List<LoanRepaymentSchedule> getRepaymentSchedule(UUID loanId) {
        return repaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
    }

    public List<LoanRepaymentSchedule> getPendingPayments(UUID loanId) {
        return repaymentScheduleRepository.findPendingPaymentsByLoanId(loanId);
    }

    public List<LoanRepaymentSchedule> getOverduePayments(UUID loanId) {
        return repaymentScheduleRepository.findOverduePaymentsByLoanId(loanId);
    }

    public List<LoanRepaymentSchedule> getOverduePayments() {
        return repaymentScheduleRepository.findOverduePayments(LocalDate.now());
    }

    public LoanRepaymentSchedule processPayment(UUID loanId, Integer installmentNumber, BigDecimal paymentAmount, String paymentMethod) {
        LoanRepaymentSchedule installment = repaymentScheduleRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber)
                .orElseThrow(() -> new RuntimeException("Installment not found"));

        if (!"PENDING".equals(installment.getPaymentStatus())) {
            throw new RuntimeException("Installment is not pending payment");
        }

        // Process payment
        installment.setPaidAmount(paymentAmount);
        installment.setPaidPrincipal(installment.getPrincipalAmount());
        installment.setPaidInterest(installment.getInterestAmount());
        installment.setPaidDate(LocalDate.now());
        installment.setPaymentMethod(paymentMethod);
        installment.setPaymentStatus("PAID");

        // Update loan balances
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
        
        loan.setOutstandingPrincipal(loan.getOutstandingPrincipal().subtract(installment.getPrincipalAmount()));
        loan.setOutstandingInterest(loan.getOutstandingInterest().subtract(installment.getInterestAmount()));
        loan.setLastPaymentDate(LocalDate.now());

        // Check if loan is fully paid
        if (loan.getOutstandingPrincipal().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus("COMPLETED");
        }

        loanRepository.save(loan);
        return repaymentScheduleRepository.save(installment);
    }

    public LoanRepaymentSchedule processPartialPayment(UUID loanId, Integer installmentNumber, BigDecimal paymentAmount, String paymentMethod) {
        LoanRepaymentSchedule installment = repaymentScheduleRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber)
                .orElseThrow(() -> new RuntimeException("Installment not found"));

        if (!"PENDING".equals(installment.getPaymentStatus())) {
            throw new RuntimeException("Installment is not pending payment");
        }

        // Process partial payment
        BigDecimal newPaidAmount = installment.getPaidAmount().add(paymentAmount);
        installment.setPaidAmount(newPaidAmount);
        installment.setPaymentMethod(paymentMethod);

        if (newPaidAmount.compareTo(installment.getTotalAmount()) >= 0) {
            // Full payment
            installment.setPaidPrincipal(installment.getPrincipalAmount());
            installment.setPaidInterest(installment.getInterestAmount());
            installment.setPaidDate(LocalDate.now());
            installment.setPaymentStatus("PAID");
        } else {
            // Partial payment
            installment.setPaymentStatus("PARTIALLY_PAID");
        }

        return repaymentScheduleRepository.save(installment);
    }

    public void markOverduePayments() {
        List<LoanRepaymentSchedule> overduePayments = repaymentScheduleRepository.findOverduePayments(LocalDate.now());
        
        for (LoanRepaymentSchedule payment : overduePayments) {
            if ("PENDING".equals(payment.getPaymentStatus())) {
                payment.setPaymentStatus("OVERDUE");
                repaymentScheduleRepository.save(payment);
            }
        }
    }

    public BigDecimal calculateLatePaymentFee(UUID loanId, Integer installmentNumber) {
        LoanRepaymentSchedule installment = repaymentScheduleRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber)
                .orElseThrow(() -> new RuntimeException("Installment not found"));

        if (!"OVERDUE".equals(installment.getPaymentStatus())) {
            return BigDecimal.ZERO;
        }

        LocalDate dueDate = installment.getDueDate();
        LocalDate currentDate = LocalDate.now();
        long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(dueDate, currentDate);

        if (daysOverdue <= 0) {
            return BigDecimal.ZERO;
        }

        // Calculate late payment fee (example: 1% per month)
        BigDecimal lateFeeRate = new BigDecimal("0.01");
        return installment.getTotalAmount().multiply(lateFeeRate)
                .multiply(new BigDecimal(daysOverdue))
                .divide(new BigDecimal("30"), 2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal calculateEarlyPaymentPenalty(UUID loanId, Integer installmentNumber) {
        LoanRepaymentSchedule installment = repaymentScheduleRepository.findByLoanIdAndInstallmentNumber(loanId, installmentNumber)
                .orElseThrow(() -> new RuntimeException("Installment not found"));

        if (!"PENDING".equals(installment.getPaymentStatus())) {
            return BigDecimal.ZERO;
        }

        // Calculate early payment penalty (example: 2% of remaining principal)
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        BigDecimal penaltyRate = new BigDecimal("0.02");
        return loan.getOutstandingPrincipal().multiply(penaltyRate);
    }

    public List<LoanRepaymentSchedule> getPaymentHistory(UUID loanId) {
        return repaymentScheduleRepository.findPaidPaymentsByLoanId(loanId);
    }

    public BigDecimal getTotalOutstandingAmount(UUID loanId) {
        return repaymentScheduleRepository.getTotalOutstandingAmountByLoanId(loanId);
    }

    public BigDecimal getTotalOverdueAmount(UUID loanId) {
        return repaymentScheduleRepository.getTotalOverdueAmountByLoanId(loanId);
    }

    public BigDecimal getTotalPaidAmount(UUID loanId) {
        return repaymentScheduleRepository.getTotalPaidAmountByLoanId(loanId);
    }

    public Long getPendingPaymentCount(UUID loanId) {
        return repaymentScheduleRepository.countPendingPaymentsByLoanId(loanId);
    }

    public Long getOverduePaymentCount(UUID loanId) {
        return repaymentScheduleRepository.countOverduePaymentsByLoanId(loanId);
    }

    public Long getPaidPaymentCount(UUID loanId) {
        return repaymentScheduleRepository.countPaidPaymentsByLoanId(loanId);
    }

    public List<LoanRepaymentSchedule> getPaymentsByDateRange(UUID loanId, LocalDate startDate, LocalDate endDate) {
        return repaymentScheduleRepository.findPaymentsByDateRange(loanId, startDate, endDate);
    }

    public void reschedulePayments(UUID loanId, int newTenureMonths) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        // Delete existing schedule
        List<LoanRepaymentSchedule> existingSchedule = repaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
        repaymentScheduleRepository.deleteAll(existingSchedule);

        // Update loan tenure
        loan.setLoanTenureMonths(newTenureMonths);
        loanRepository.save(loan);

        // Generate new schedule
        generateRepaymentSchedule(loan);
    }

    public void applyGracePeriod(UUID loanId, int gracePeriodDays) {
        List<LoanRepaymentSchedule> schedule = repaymentScheduleRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId);
        
        for (LoanRepaymentSchedule installment : schedule) {
            if ("PENDING".equals(installment.getPaymentStatus())) {
                installment.setGracePeriodEndDate(installment.getDueDate().plusDays(gracePeriodDays));
                installment.setIsGracePeriod(true);
                repaymentScheduleRepository.save(installment);
            }
        }
    }
}
