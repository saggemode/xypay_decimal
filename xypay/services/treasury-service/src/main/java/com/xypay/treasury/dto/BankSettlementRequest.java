package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BankSettlementRequest {
    private String settlementType; // SWIFT, ACH, RTGS, FEDWIRE, SEPA
    private String currency;
    private BigDecimal amount;
    private String sourceBankCode;
    private String sourceBankName;
    private String sourceAccountNumber;
    private String destinationBankCode;
    private String destinationBankName;
    private String destinationAccountNumber;
    private String beneficiaryName;
    private String beneficiaryAddress;
    private String paymentPurpose;
    private LocalDate valueDate;
    private String priority = "NORMAL"; // URGENT, HIGH, NORMAL, LOW
    private String createdBy;
    private BigDecimal exchangeRate;
    private String originalCurrency;
    private BigDecimal originalAmount;
}
