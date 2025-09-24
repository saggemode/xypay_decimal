package com.xypay.tenant.repository;

import com.xypay.tenant.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    
    Optional<Tenant> findByCode(String code);
    
    boolean existsByCode(String code);
    
    List<Tenant> findByStatus(String status);
    
    List<Tenant> findByCountry(String country);
    
    List<Tenant> findByCurrency(String currency);
}
