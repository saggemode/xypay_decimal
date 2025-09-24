package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CashFlowRequest {
    private String currency;
    private BigDecimal amount;
    private String flowType; // INFLOW, OUTFLOW
    private String category; // OPERATIONAL, INVESTMENT, FINANCING, SETTLEMENT
    private String subCategory;
    private UUID sourceAccountId;
    private UUID destinationAccountId;
    private String referenceNumber;
    private String description;
    private LocalDate valueDate;
    private LocalDate settlementDate;
    private String priority = "NORMAL"; // HIGH, NORMAL, LOW
    private String createdBy;
}
