package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {

    Optional<LoanApplication> findByApplicationReference(String applicationReference);

    List<LoanApplication> findByCustomerIdOrderByApplicationDateDesc(UUID customerId);

    List<LoanApplication> findByAccountIdOrderByApplicationDateDesc(UUID accountId);

    List<LoanApplication> findByStatusOrderByApplicationDateDesc(String status);

    List<LoanApplication> findByLoanTypeOrderByApplicationDateDesc(String loanType);

    @Query("SELECT la FROM LoanApplication la WHERE la.status = 'SUBMITTED' AND la.applicationDate <= :date")
    List<LoanApplication> findPendingApplications(@Param("date") LocalDate date);

    @Query("SELECT COUNT(la) FROM LoanApplication la WHERE la.customerId = :customerId AND la.status = 'SUBMITTED'")
    Long countPendingApplicationsByCustomer(@Param("customerId") UUID customerId);

    @Query("SELECT la FROM LoanApplication la WHERE la.status = 'APPROVED' AND la.decisionDate <= :date")
    List<LoanApplication> findApprovedApplicationsPendingDisbursement(@Param("date") LocalDate date);
}
