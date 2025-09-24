package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "standing_instructions",
    indexes = {
        @Index(name = "idx_si_account", columnList = "account_id"),
        @Index(name = "idx_si_status", columnList = "status"),
        @Index(name = "idx_si_next_execution", columnList = "next_execution_date")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StandingInstruction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50, nullable = false)
    private InstructionType type;

    @Column(name = "amount", precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @Column(name = "frequency", length = 20, nullable = false)
    private String frequency; // DAILY, WEEKLY, MONTHLY, etc.

    @Column(name = "next_execution_date", nullable = false)
    private LocalDateTime nextExecutionDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private Status status = Status.ACTIVE;

    @Column(name = "beneficiary_account", length = 50)
    private String beneficiaryAccount;

    @Column(name = "beneficiary_name", length = 100)
    private String beneficiaryName;

    @Column(name = "beneficiary_bank", length = 100)
    private String beneficiaryBank;

    @Column(name = "reference", length = 100)
    private String reference;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public enum InstructionType {
        TRANSFER, PAYMENT, INVESTMENT
    }

    public enum Status {
        ACTIVE, INACTIVE, COMPLETED, CANCELLED
    }
}