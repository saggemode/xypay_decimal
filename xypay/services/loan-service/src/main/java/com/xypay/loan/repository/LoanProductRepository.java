package com.xypay.loan.repository;

import com.xypay.loan.domain.LoanProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanProductRepository extends JpaRepository<LoanProduct, UUID> {

    Optional<LoanProduct> findByProductCode(String productCode);

    List<LoanProduct> findByLoanTypeAndIsActiveTrue(String loanType);

    List<LoanProduct> findByIsActiveTrue();

    List<LoanProduct> findByRiskCategoryAndIsActiveTrue(String riskCategory);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.minLoanAmount <= :amount AND p.maxLoanAmount >= :amount")
    List<LoanProduct> findEligibleProductsByAmount(@Param("amount") BigDecimal amount);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.minCreditScore <= :creditScore AND p.maxCreditScore >= :creditScore")
    List<LoanProduct> findEligibleProductsByCreditScore(@Param("creditScore") Integer creditScore);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.loanType = :loanType AND p.minLoanAmount <= :amount AND p.maxLoanAmount >= :amount AND p.minCreditScore <= :creditScore AND p.maxCreditScore >= :creditScore")
    List<LoanProduct> findEligibleProducts(@Param("loanType") String loanType, @Param("amount") BigDecimal amount, @Param("creditScore") Integer creditScore);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.requiresCollateral = :requiresCollateral")
    List<LoanProduct> findByCollateralRequirement(@Param("requiresCollateral") Boolean requiresCollateral);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.isDigitalOnly = :isDigitalOnly")
    List<LoanProduct> findByDigitalOnly(@Param("isDigitalOnly") Boolean isDigitalOnly);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.requiresGuarantor = :requiresGuarantor")
    List<LoanProduct> findByGuarantorRequirement(@Param("requiresGuarantor") Boolean requiresGuarantor);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.islamicStructure = :islamicStructure")
    List<LoanProduct> findByIslamicStructure(@Param("islamicStructure") String islamicStructure);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true ORDER BY p.defaultInterestRate ASC")
    List<LoanProduct> findAllActiveOrderByInterestRate();

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = true AND p.loanType = :loanType ORDER BY p.defaultInterestRate ASC")
    List<LoanProduct> findByLoanTypeOrderByInterestRate(@Param("loanType") String loanType);

    @Query("SELECT COUNT(p) FROM LoanProduct p WHERE p.isActive = true")
    Long countActiveProducts();

    @Query("SELECT p.loanType, COUNT(p) FROM LoanProduct p WHERE p.isActive = true GROUP BY p.loanType")
    List<Object[]> countProductsByLoanType();
}
