package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class LiquidityRequest {
    private String currency;
    private LocalDate fromDate;
    private LocalDate toDate;
    private BigDecimal amount;
    private String liquidityType; // DAILY, WEEKLY, MONTHLY
}
