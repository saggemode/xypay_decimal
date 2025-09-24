package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FXTradeRequest {
    private String tradeType; // SPOT, FORWARD, SWAP, OPTION
    private String baseCurrency;
    private String quoteCurrency;
    private BigDecimal baseAmount;
    private BigDecimal quoteAmount;
    private BigDecimal exchangeRate;
    private LocalDate tradeDate;
    private LocalDate valueDate;
    private String counterparty;
    private String counterpartyBank;
    private String counterpartySwift;
    private String ourBank;
    private String ourSwift;
    private String tradeDirection; // BUY, SELL
    private BigDecimal commission;
    private BigDecimal spread;
    private BigDecimal marketRate;
    private BigDecimal hedgeRatio;
    private String riskCategory; // LOW, MEDIUM, HIGH
    private Boolean regulatoryReporting = false;
    private String createdBy;
}
