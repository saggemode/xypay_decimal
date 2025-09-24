package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanResponse {

    private UUID loanId;
    private String loanReference;
    private UUID customerId;
    private UUID accountId;
    private String loanType;
    private BigDecimal loanAmount;
    private BigDecimal approvedAmount;
    private BigDecimal interestRate;
    private Integer loanTenureMonths;
    private BigDecimal monthlyPayment;
    private BigDecimal totalInterest;
    private BigDecimal totalAmount;
    private BigDecimal outstandingPrincipal;
    private BigDecimal outstandingInterest;
    private String status;
    private LocalDate applicationDate;
    private LocalDate approvalDate;
    private LocalDate disbursementDate;
    private LocalDate maturityDate;
    private LocalDate nextPaymentDate;
    private LocalDate lastPaymentDate;
    private Integer creditScore;
    private String riskRating;
    private BigDecimal collateralValue;
    private String collateralType;
    private String guarantorName;
    private String guarantorPhone;
    private String purpose;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean success;
    private String message;
    private String errorCode;
    private String errorMessage;
}
