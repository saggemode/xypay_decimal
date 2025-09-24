package com.xypay.loan.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegulatoryRequirementRequest {

    @NotBlank(message = "Requirement code is required")
    private String requirementCode;

    @NotBlank(message = "Requirement name is required")
    private String requirementName;

    private String requirementDescription;

    @NotBlank(message = "Regulatory authority is required")
    private String regulatoryAuthority; // CBN, SEC, NDIC, etc.

    @NotBlank(message = "Reporting frequency is required")
    private String reportingFrequency; // DAILY, WEEKLY, MONTHLY, QUARTERLY, ANNUALLY

    @NotNull(message = "Reporting deadline days is required")
    @Min(value = 1, message = "Reporting deadline must be at least 1 day")
    private Integer reportingDeadlineDays;

    @NotBlank(message = "Report format is required")
    private String reportFormat; // PDF, EXCEL, CSV, XML

    @NotNull(message = "Is mandatory flag is required")
    private Boolean isMandatory = true;

    @NotNull(message = "Is active flag is required")
    private Boolean isActive = true;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;

    private LocalDate expiryDate;

    private BigDecimal penaltyAmount;

    private String penaltyCurrency = "NGN";

    private List<String> escalationLevels;

    private List<String> dataRequirements;

    private List<String> validationRules;

    private String approvalWorkflow; // JSON

    private String notificationSettings; // JSON

    private String createdBy;

    private String updatedBy;
}
