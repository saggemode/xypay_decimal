package com.xypay.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountLimitDTO {
    
    private String id;
    private String accountId;
    private String limitType;
    private BigDecimal limitAmount;
    private BigDecimal usedAmount;
    private BigDecimal availableAmount;
    private String status;
    private LocalDateTime effectiveDate;
    private LocalDateTime expiryDate;
    private String resetFrequency;
    private LocalDateTime lastResetDate;
    private LocalDateTime nextResetDate;
    private Boolean autoResetEnabled;
    private BigDecimal alertThresholdPercentage;
    private Boolean alertSent;
    private LocalDateTime lastAlertSent;
    private String currency;
    private String description;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
