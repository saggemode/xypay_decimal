package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanRepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LoanRepaymentScheduleRepository extends JpaRepository<LoanRepaymentSchedule, UUID> {

    List<LoanRepaymentSchedule> findByLoanIdOrderByInstallmentNumberAsc(UUID loanId);

    List<LoanRepaymentSchedule> findByLoanIdAndPaymentStatus(UUID loanId, String paymentStatus);

    List<LoanRepaymentSchedule> findByLoanIdAndDueDateBetween(UUID loanId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PENDING' ORDER BY s.dueDate ASC")
    List<LoanRepaymentSchedule> findPendingPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'OVERDUE' ORDER BY s.dueDate ASC")
    List<LoanRepaymentSchedule> findOverduePaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.dueDate < :currentDate AND s.paymentStatus = 'PENDING'")
    List<LoanRepaymentSchedule> findOverduePayments(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.dueDate <= :currentDate AND s.paymentStatus = 'PENDING'")
    List<LoanRepaymentSchedule> findDuePaymentsByLoanId(@Param("loanId") UUID loanId, @Param("currentDate") LocalDate currentDate);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.installmentNumber = :installmentNumber")
    LoanRepaymentSchedule findByLoanIdAndInstallmentNumber(@Param("loanId") UUID loanId, @Param("installmentNumber") Integer installmentNumber);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus IN ('PENDING', 'OVERDUE') ORDER BY s.dueDate ASC")
    List<LoanRepaymentSchedule> findOutstandingPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PAID' ORDER BY s.paidDate DESC")
    List<LoanRepaymentSchedule> findPaidPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT COUNT(s) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PENDING'")
    Long countPendingPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT COUNT(s) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'OVERDUE'")
    Long countOverduePaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT COUNT(s) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PAID'")
    Long countPaidPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT SUM(s.totalAmount) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PENDING'")
    java.math.BigDecimal getTotalOutstandingAmountByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT SUM(s.totalAmount) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'OVERDUE'")
    java.math.BigDecimal getTotalOverdueAmountByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT SUM(s.paidAmount) FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.paymentStatus = 'PAID'")
    java.math.BigDecimal getTotalPaidAmountByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.isGracePeriod = true AND s.paymentStatus = 'PENDING'")
    List<LoanRepaymentSchedule> findGracePeriodPaymentsByLoanId(@Param("loanId") UUID loanId);

    @Query("SELECT s FROM LoanRepaymentSchedule s WHERE s.loanId = :loanId AND s.dueDate BETWEEN :startDate AND :endDate ORDER BY s.dueDate ASC")
    List<LoanRepaymentSchedule> findPaymentsByDateRange(@Param("loanId") UUID loanId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
