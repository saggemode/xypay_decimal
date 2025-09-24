package com.xypay.treasury.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InvestmentRequest {
    private String investmentType; // BOND, STOCK, MUTUAL_FUND, CD, MONEY_MARKET, TREASURY_BILL
    private String currency;
    private BigDecimal principalAmount;
    private BigDecimal interestRate;
    private LocalDate maturityDate;
    private LocalDate purchaseDate;
    private String issuerName;
    private String issuerRating;
    private String cusipNumber;
    private String isinNumber;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal couponRate;
    private String couponFrequency; // MONTHLY, QUARTERLY, SEMI_ANNUAL, ANNUAL
    private LocalDate nextCouponDate;
    private String riskRating; // AAA, AA, A, BBB, BB, B, CCC, CC, C, D
    private String liquidityRating; // HIGH, MEDIUM, LOW
    private String createdBy;
}
