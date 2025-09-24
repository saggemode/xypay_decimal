package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DepositRequest {
    private String depositType; // SAVINGS, CHECKING, TIME_DEPOSIT, CERTIFICATE_OF_DEPOSIT
    private String currency;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private LocalDate maturityDate;
    private LocalDate openingDate;
    private String bankName;
    private String bankCode;
    private String accountNumber;
    private String routingNumber;
    private String swiftCode;
    private String interestCalculationMethod; // SIMPLE, COMPOUND
    private String compoundingFrequency; // DAILY, MONTHLY, QUARTERLY, ANNUALLY
    private BigDecimal minimumBalance;
    private BigDecimal penaltyRate;
    private String riskRating; // AAA, AA, A, BBB, BB, B, CCC, CC, C, D
    private BigDecimal insuredAmount;
    private String insuranceProvider;
    private String createdBy;
}
