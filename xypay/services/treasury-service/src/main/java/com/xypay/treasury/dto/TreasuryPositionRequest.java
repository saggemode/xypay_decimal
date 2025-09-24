package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TreasuryPositionRequest {
    private String currency;
    private BigDecimal amount;
    private String positionType; // CASH, INVESTMENT, LOAN
    private LocalDate valueDate;
    private String description;
    private String riskRating;
}
