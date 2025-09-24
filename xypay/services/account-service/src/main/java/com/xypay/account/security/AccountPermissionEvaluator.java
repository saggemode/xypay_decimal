package com.xypay.account.security;

import com.xypay.account.service.EnhancedAccountService;
import com.xypay.account.repository.AccountRepository;
import com.xypay.common.entity.Account;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.Collection;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountPermissionEvaluator implements PermissionEvaluator {

    private final EnhancedAccountService enhancedAccountService;
    private final AccountRepository accountRepository;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || targetDomainObject == null || permission == null) {
            return false;
        }

        String permissionString = permission.toString();
        String username = authentication.getName();
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        log.debug("Checking permission: {} for user: {} on object: {}", 
                 permissionString, username, targetDomainObject);

        // Admin has all permissions
        if (hasRole(authorities, "ROLE_ADMIN")) {
            return true;
        }

        // Handle different permission types
        switch (permissionString) {
            case "READ_ACCOUNT":
                return hasReadAccountPermission(targetDomainObject, authorities, username);
            case "WRITE_ACCOUNT":
                return hasWriteAccountPermission(targetDomainObject, authorities, username);
            case "MANAGE_ACCOUNT":
                return hasManageAccountPermission(targetDomainObject, authorities, username);
            case "VIEW_BALANCE":
                return hasViewBalancePermission(targetDomainObject, authorities, username);
            case "MODIFY_BALANCE":
                return hasModifyBalancePermission(targetDomainObject, authorities, username);
            case "MANAGE_LIMITS":
                return hasManageLimitsPermission(targetDomainObject, authorities, username);
            case "MANAGE_HOLDS":
                return hasManageHoldsPermission(targetDomainObject, authorities, username);
            case "VIEW_LIFECYCLE":
                return hasViewLifecyclePermission(targetDomainObject, authorities, username);
            default:
                log.warn("Unknown permission: {}", permissionString);
                return false;
        }
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (authentication == null || targetId == null || targetType == null || permission == null) {
            return false;
        }

        try {
            UUID accountId = UUID.fromString(targetId.toString());
            // Get account from repository directly since we need the entity, not DTO
            Account account = accountRepository.findById(accountId).orElse(null);
            if (account == null) {
                return false;
            }
            return hasPermission(authentication, account, permission);
        } catch (Exception e) {
            log.error("Error evaluating permission for targetId: {} targetType: {} permission: {}", 
                     targetId, targetType, permission, e);
            return false;
        }
    }

    private boolean hasReadAccountPermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Account managers, customer service, and auditors can read accounts
        if (hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_CUSTOMER_SERVICE", "ROLE_AUDITOR")) {
            return true;
        }

        // Customers can read their own accounts
        if (hasRole(authorities, "ROLE_CUSTOMER") && isAccountOwner(targetDomainObject, username)) {
            return true;
        }

        return false;
    }

    private boolean hasWriteAccountPermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Only account managers can write to accounts
        if (hasRole(authorities, "ROLE_ACCOUNT_MANAGER")) {
            return true;
        }

        // Customers can update their own account preferences (limited fields)
        if (hasRole(authorities, "ROLE_CUSTOMER") && isAccountOwner(targetDomainObject, username)) {
            return true;
        }

        return false;
    }

    private boolean hasManageAccountPermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Only account managers and admins can manage accounts
        return hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_ADMIN");
    }

    private boolean hasViewBalancePermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Account managers, customer service, and auditors can view balances
        if (hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_CUSTOMER_SERVICE", "ROLE_AUDITOR")) {
            return true;
        }

        // Customers can view their own account balances
        if (hasRole(authorities, "ROLE_CUSTOMER") && isAccountOwner(targetDomainObject, username)) {
            return true;
        }

        return false;
    }

    private boolean hasModifyBalancePermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Only treasury and account managers can modify balances
        return hasAnyRole(authorities, "ROLE_TREASURY", "ROLE_ACCOUNT_MANAGER", "ROLE_ADMIN");
    }

    private boolean hasManageLimitsPermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Only account managers can manage limits
        return hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_ADMIN");
    }

    private boolean hasManageHoldsPermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Account managers and compliance can manage holds
        return hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_COMPLIANCE", "ROLE_ADMIN");
    }

    private boolean hasViewLifecyclePermission(Object targetDomainObject, Collection<? extends GrantedAuthority> authorities, String username) {
        // Account managers, auditors, and analysts can view lifecycle events
        if (hasAnyRole(authorities, "ROLE_ACCOUNT_MANAGER", "ROLE_AUDITOR", "ROLE_ANALYST")) {
            return true;
        }

        // Customers can view their own account lifecycle events
        if (hasRole(authorities, "ROLE_CUSTOMER") && isAccountOwner(targetDomainObject, username)) {
            return true;
        }

        return false;
    }

    private boolean hasRole(Collection<? extends GrantedAuthority> authorities, String role) {
        return authorities.stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    private boolean hasAnyRole(Collection<? extends GrantedAuthority> authorities, String... roles) {
        return authorities.stream()
                .anyMatch(authority -> {
                    for (String role : roles) {
                        if (authority.getAuthority().equals(role)) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    private boolean isAccountOwner(Object targetDomainObject, String username) {
        if (targetDomainObject instanceof Account) {
            Account account = (Account) targetDomainObject;
            return account.getCustomerId().equals(username);
        }
        return false;
    }
}
