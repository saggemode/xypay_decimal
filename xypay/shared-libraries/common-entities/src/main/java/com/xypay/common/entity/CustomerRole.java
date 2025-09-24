package com.xypay.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "customer_roles",
    indexes = {
        @Index(name = "idx_role_name", columnList = "name"),
        @Index(name = "idx_role_type", columnList = "role_type")
    })
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CustomerRole extends BaseEntity {

    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", length = 20, nullable = false)
    private RoleType roleType;

    @Column(name = "permissions", columnDefinition = "TEXT")
    private String permissions; // JSON array of permissions

    @Column(name = "is_system_role")
    private Boolean isSystemRole = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CustomerRoleAssignment> roleAssignments;

    public enum RoleType {
        INDIVIDUAL,
        CORPORATE,
        ADMIN,
        COMPLIANCE,
        CUSTOMER_SERVICE
    }
}
