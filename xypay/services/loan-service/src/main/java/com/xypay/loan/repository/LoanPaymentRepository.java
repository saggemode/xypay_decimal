package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanPaymentRepository extends JpaRepository<LoanPayment, UUID> {

    Optional<LoanPayment> findByPaymentReference(String paymentReference);

    List<LoanPayment> findByLoanIdOrderByDueDateDesc(UUID loanId);

    List<LoanPayment> findByCustomerIdOrderByDueDateDesc(UUID customerId);

    List<LoanPayment> findByAccountIdOrderByDueDateDesc(UUID accountId);

    List<LoanPayment> findByStatusOrderByDueDateDesc(String status);

    @Query("SELECT lp FROM LoanPayment lp WHERE lp.dueDate <= :date AND lp.status = 'PENDING'")
    List<LoanPayment> findOverduePayments(@Param("date") LocalDate date);

    @Query("SELECT lp FROM LoanPayment lp WHERE lp.dueDate = :date AND lp.status = 'PENDING'")
    List<LoanPayment> findPaymentsDueToday(@Param("date") LocalDate date);

    @Query("SELECT SUM(lp.paymentAmount) FROM LoanPayment lp WHERE lp.loanId = :loanId AND lp.status = 'COMPLETED'")
    java.math.BigDecimal sumCompletedPaymentsByLoan(@Param("loanId") UUID loanId);

    @Query("SELECT COUNT(lp) FROM LoanPayment lp WHERE lp.loanId = :loanId AND lp.status = 'COMPLETED'")
    Long countCompletedPaymentsByLoan(@Param("loanId") UUID loanId);

    @Query("SELECT lp FROM LoanPayment lp WHERE lp.loanId = :loanId AND lp.status = 'COMPLETED' ORDER BY lp.paymentDate DESC")
    List<LoanPayment> findCompletedPaymentsByLoan(@Param("loanId") UUID loanId);
}
