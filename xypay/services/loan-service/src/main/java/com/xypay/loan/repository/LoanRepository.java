package com.xypay.loan.repository;

import com.xypay.loan.domain.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    Optional<Loan> findByLoanReference(String loanReference);

    List<Loan> findByCustomerIdOrderByApplicationDateDesc(UUID customerId);

    List<Loan> findByAccountIdOrderByApplicationDateDesc(UUID accountId);

    List<Loan> findByStatusOrderByApplicationDateDesc(String status);

    List<Loan> findByLoanTypeOrderByApplicationDateDesc(String loanType);

    @Query("SELECT l FROM Loan l WHERE l.nextPaymentDate <= :date AND l.status = 'ACTIVE'")
    List<Loan> findLoansWithDuePayments(@Param("date") LocalDate date);

    @Query("SELECT l FROM Loan l WHERE l.lastPaymentDate < :date AND l.status = 'ACTIVE'")
    List<Loan> findOverdueLoans(@Param("date") LocalDate date);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.customerId = :customerId AND l.status = 'ACTIVE'")
    Long countActiveLoansByCustomer(@Param("customerId") UUID customerId);

    @Query("SELECT SUM(l.outstandingPrincipal) FROM Loan l WHERE l.customerId = :customerId AND l.status = 'ACTIVE'")
    java.math.BigDecimal sumOutstandingLoansByCustomer(@Param("customerId") UUID customerId);

    @Query("SELECT l FROM Loan l WHERE l.maturityDate <= :date AND l.status = 'ACTIVE'")
    List<Loan> findMaturedLoans(@Param("date") LocalDate date);
}
