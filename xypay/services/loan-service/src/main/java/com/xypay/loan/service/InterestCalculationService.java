package com.xypay.loan.service;

import com.xypay.loan.domain.Loan;
import com.xypay.loan.domain.LoanRepaymentSchedule;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class InterestCalculationService {

    public List<LoanRepaymentSchedule> generateRepaymentSchedule(Loan loan) {
        List<LoanRepaymentSchedule> schedule = new ArrayList<>();
        
        BigDecimal principal = loan.getApprovedAmount();
        BigDecimal rate = loan.getInterestRate();
        int months = loan.getLoanTenureMonths();
        String calculationMethod = getCalculationMethod(loan.getLoanType());
        
        switch (calculationMethod) {
            case "REDUCING_BALANCE":
                return generateReducingBalanceSchedule(loan, principal, rate, months);
            case "FLAT_RATE":
                return generateFlatRateSchedule(loan, principal, rate, months);
            case "EFFECTIVE_RATE":
                return generateEffectiveRateSchedule(loan, principal, rate, months);
            case "SIMPLE":
                return generateSimpleInterestSchedule(loan, principal, rate, months);
            default:
                return generateReducingBalanceSchedule(loan, principal, rate, months);
        }
    }

    private List<LoanRepaymentSchedule> generateReducingBalanceSchedule(Loan loan, BigDecimal principal, 
                                                                       BigDecimal rate, int months) {
        List<LoanRepaymentSchedule> schedule = new ArrayList<>();
        BigDecimal monthlyRate = rate.divide(new BigDecimal("12"), 8, RoundingMode.HALF_UP);
        BigDecimal remainingPrincipal = principal;
        
        // Calculate monthly payment using PMT formula
        BigDecimal monthlyPayment = calculateMonthlyPayment(principal, monthlyRate, months);
        
        for (int i = 1; i <= months; i++) {
            LoanRepaymentSchedule installment = new LoanRepaymentSchedule();
            installment.setLoanId(loan.getId());
            installment.setInstallmentNumber(i);
            installment.setDueDate(loan.getApprovalDate().plusMonths(i));
            
            BigDecimal interestAmount = remainingPrincipal.multiply(monthlyRate)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalAmount = monthlyPayment.subtract(interestAmount);
            
            // Adjust for last payment
            if (i == months) {
                principalAmount = remainingPrincipal;
                monthlyPayment = principalAmount.add(interestAmount);
            }
            
            installment.setPrincipalAmount(principalAmount);
            installment.setInterestAmount(interestAmount);
            installment.setTotalAmount(monthlyPayment);
            installment.setOutstandingPrincipal(remainingPrincipal);
            installment.setOutstandingInterest(interestAmount);
            installment.setPaymentStatus("PENDING");
            
            schedule.add(installment);
            
            remainingPrincipal = remainingPrincipal.subtract(principalAmount);
        }
        
        return schedule;
    }

    private List<LoanRepaymentSchedule> generateFlatRateSchedule(Loan loan, BigDecimal principal, 
                                                                BigDecimal rate, int months) {
        List<LoanRepaymentSchedule> schedule = new ArrayList<>();
        BigDecimal totalInterest = principal.multiply(rate).multiply(new BigDecimal(months))
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyPayment = principal.add(totalInterest).divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyInterest = totalInterest.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyPrincipal = principal.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        
        for (int i = 1; i <= months; i++) {
            LoanRepaymentSchedule installment = new LoanRepaymentSchedule();
            installment.setLoanId(loan.getId());
            installment.setInstallmentNumber(i);
            installment.setDueDate(loan.getApprovalDate().plusMonths(i));
            installment.setPrincipalAmount(monthlyPrincipal);
            installment.setInterestAmount(monthlyInterest);
            installment.setTotalAmount(monthlyPayment);
            installment.setOutstandingPrincipal(principal.subtract(monthlyPrincipal.multiply(new BigDecimal(i))));
            installment.setOutstandingInterest(monthlyInterest);
            installment.setPaymentStatus("PENDING");
            
            schedule.add(installment);
        }
        
        return schedule;
    }

    private List<LoanRepaymentSchedule> generateEffectiveRateSchedule(Loan loan, BigDecimal principal, 
                                                                     BigDecimal rate, int months) {
        // Effective rate calculation with compounding
        List<LoanRepaymentSchedule> schedule = new ArrayList<>();
        BigDecimal monthlyRate = rate.divide(new BigDecimal("12"), 8, RoundingMode.HALF_UP);
        BigDecimal remainingPrincipal = principal;
        
        for (int i = 1; i <= months; i++) {
            LoanRepaymentSchedule installment = new LoanRepaymentSchedule();
            installment.setLoanId(loan.getId());
            installment.setInstallmentNumber(i);
            installment.setDueDate(loan.getApprovalDate().plusMonths(i));
            
            // Calculate interest with compounding
            BigDecimal interestAmount = remainingPrincipal.multiply(monthlyRate)
                    .multiply(BigDecimal.ONE.add(monthlyRate).pow(i - 1))
                    .setScale(2, RoundingMode.HALF_UP);
            
            BigDecimal principalAmount = principal.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
            BigDecimal totalAmount = principalAmount.add(interestAmount);
            
            installment.setPrincipalAmount(principalAmount);
            installment.setInterestAmount(interestAmount);
            installment.setTotalAmount(totalAmount);
            installment.setOutstandingPrincipal(remainingPrincipal);
            installment.setOutstandingInterest(interestAmount);
            installment.setPaymentStatus("PENDING");
            
            schedule.add(installment);
            
            remainingPrincipal = remainingPrincipal.subtract(principalAmount);
        }
        
        return schedule;
    }

    private List<LoanRepaymentSchedule> generateSimpleInterestSchedule(Loan loan, BigDecimal principal, 
                                                                      BigDecimal rate, int months) {
        List<LoanRepaymentSchedule> schedule = new ArrayList<>();
        BigDecimal totalInterest = principal.multiply(rate).multiply(new BigDecimal(months))
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyInterest = totalInterest.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyPrincipal = principal.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        BigDecimal monthlyPayment = monthlyPrincipal.add(monthlyInterest);
        
        for (int i = 1; i <= months; i++) {
            LoanRepaymentSchedule installment = new LoanRepaymentSchedule();
            installment.setLoanId(loan.getId());
            installment.setInstallmentNumber(i);
            installment.setDueDate(loan.getApprovalDate().plusMonths(i));
            installment.setPrincipalAmount(monthlyPrincipal);
            installment.setInterestAmount(monthlyInterest);
            installment.setTotalAmount(monthlyPayment);
            installment.setOutstandingPrincipal(principal.subtract(monthlyPrincipal.multiply(new BigDecimal(i))));
            installment.setOutstandingInterest(monthlyInterest);
            installment.setPaymentStatus("PENDING");
            
            schedule.add(installment);
        }
        
        return schedule;
    }

    public BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal monthlyRate, int months) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        }
        
        BigDecimal numerator = principal.multiply(monthlyRate)
                .multiply(BigDecimal.ONE.add(monthlyRate).pow(months));
        BigDecimal denominator = BigDecimal.ONE.add(monthlyRate).pow(months).subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateInterestAccrued(BigDecimal principal, BigDecimal rate, LocalDate fromDate, LocalDate toDate) {
        long days = ChronoUnit.DAYS.between(fromDate, toDate);
        BigDecimal dailyRate = rate.divide(new BigDecimal("365"), 8, RoundingMode.HALF_UP);
        return principal.multiply(dailyRate).multiply(new BigDecimal(days))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateLatePaymentFee(BigDecimal overdueAmount, BigDecimal lateFeeRate, int daysOverdue) {
        if (daysOverdue <= 0) {
            return BigDecimal.ZERO;
        }
        
        return overdueAmount.multiply(lateFeeRate).multiply(new BigDecimal(daysOverdue))
                .divide(new BigDecimal("365"), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateEarlyPaymentPenalty(BigDecimal remainingPrincipal, BigDecimal penaltyRate, 
                                                  int monthsRemaining) {
        if (monthsRemaining <= 0) {
            return BigDecimal.ZERO;
        }
        
        return remainingPrincipal.multiply(penaltyRate).multiply(new BigDecimal(monthsRemaining))
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateEffectiveInterestRate(BigDecimal principal, BigDecimal totalInterest, int months) {
        if (principal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalAmount = principal.add(totalInterest);
        BigDecimal monthlyRate = totalAmount.divide(principal, 8, RoundingMode.HALF_UP)
                .pow(1).divide(new BigDecimal(months), 8, RoundingMode.HALF_UP)
                .subtract(BigDecimal.ONE);
        
        return monthlyRate.multiply(new BigDecimal("12")).setScale(4, RoundingMode.HALF_UP);
    }

    private String getCalculationMethod(String loanType) {
        switch (loanType) {
            case "MORTGAGE":
                return "REDUCING_BALANCE";
            case "PERSONAL":
                return "REDUCING_BALANCE";
            case "AUTO":
                return "FLAT_RATE";
            case "BUSINESS":
                return "EFFECTIVE_RATE";
            default:
                return "REDUCING_BALANCE";
        }
    }
}
