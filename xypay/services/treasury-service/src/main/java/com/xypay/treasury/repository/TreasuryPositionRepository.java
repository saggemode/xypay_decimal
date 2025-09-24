package com.xypay.treasury.repository;

import com.xypay.treasury.domain.TreasuryPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TreasuryPositionRepository extends JpaRepository<TreasuryPosition, UUID> {
    
    List<TreasuryPosition> findByCurrency(String currency);
    
    List<TreasuryPosition> findByPositionType(String positionType);
    
    List<TreasuryPosition> findByStatus(String status);
    
    List<TreasuryPosition> findByRiskRating(String riskRating);
}
