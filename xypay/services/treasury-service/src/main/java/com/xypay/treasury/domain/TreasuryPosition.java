package com.xypay.treasury.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "treasury_positions")
public class TreasuryPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "position_type", nullable = false)
    private String positionType; // CASH, INVESTMENT, LOAN

    @Column(name = "value_date", nullable = false)
    private LocalDate valueDate;

    @Column(name = "description")
    private String description;

    @Column(name = "risk_rating")
    private String riskRating;

    @Column(name = "status")
    private String status = "ACTIVE"; // ACTIVE, CLOSED, MATURED

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
