package com.xypay.loan.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "application_reference", unique = true, nullable = false)
    private String applicationReference;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "loan_type", nullable = false)
    private String loanType; // PERSONAL, BUSINESS, MORTGAGE, AUTO

    @Column(name = "requested_amount", nullable = false)
    private BigDecimal requestedAmount;

    @Column(name = "loan_tenure_months", nullable = false)
    private Integer loanTenureMonths;

    @Column(name = "purpose", nullable = false)
    private String purpose;

    @Column(name = "monthly_income")
    private BigDecimal monthlyIncome;

    @Column(name = "employment_status")
    private String employmentStatus; // EMPLOYED, SELF_EMPLOYED, UNEMPLOYED, RETIRED

    @Column(name = "employer_name")
    private String employerName;

    @Column(name = "employment_duration_months")
    private Integer employmentDurationMonths;

    @Column(name = "existing_loans")
    private BigDecimal existingLoans;

    @Column(name = "existing_monthly_payments")
    private BigDecimal existingMonthlyPayments;

    @Column(name = "credit_score")
    private Integer creditScore;

    @Column(name = "status", nullable = false)
    private String status = "SUBMITTED"; // SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, CANCELLED

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "decision_date")
    private LocalDate decisionDate;

    @Column(name = "approved_amount")
    private BigDecimal approvedAmount;

    @Column(name = "approved_interest_rate")
    private BigDecimal approvedInterestRate;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "reviewer_notes")
    private String reviewerNotes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (applicationDate == null) {
            applicationDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
