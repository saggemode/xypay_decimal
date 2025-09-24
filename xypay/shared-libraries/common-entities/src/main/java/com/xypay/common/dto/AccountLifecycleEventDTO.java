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
public class AccountLifecycleEventDTO {
    
    private String id;
    private String accountId;
    private String customerId;
    private String corporateCustomerId;
    private String eventType;
    private LocalDateTime eventTimestamp;
    private String eventDescription;
    private String previousStatus;
    private String newStatus;
    private String triggeredBy;
    private String triggerReason;
    private String eventData;
    private Boolean isAutomated;
    private Boolean requiresApproval;
    private String approvedBy;
    private LocalDateTime approvedAt;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}