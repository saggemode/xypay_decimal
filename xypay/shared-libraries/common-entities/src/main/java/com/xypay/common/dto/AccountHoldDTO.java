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
public class AccountHoldDTO {
    
    private String id;
    private String accountId;
    private String holdReference;
    private String holdType;
    private BigDecimal holdAmount;
    private BigDecimal originalAmount;
    private BigDecimal remainingAmount;
    private String status;
    private String currency;
    private String reason;
    private String description;
    private LocalDateTime placedDate;
    private LocalDateTime expiryDate;
    private LocalDateTime releasedDate;
    private String releasedBy;
    private String releasedReason;
    private String transactionReference;
    private String externalReference;
    private Boolean isAutomaticRelease;
    private String autoReleaseConditions;
    private String relatedHoldId;
    private String priority;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
