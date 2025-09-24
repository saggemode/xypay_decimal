package com.xypay.loan.service;

import com.xypay.loan.domain.LoanProduct;
import com.xypay.loan.dto.LoanProductRequest;
import com.xypay.loan.repository.LoanProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class LoanProductService {

    @Autowired
    private LoanProductRepository loanProductRepository;

    public LoanProduct createLoanProduct(LoanProductRequest request) {
        // Check if product code already exists
        if (loanProductRepository.findByProductCode(request.getProductCode()).isPresent()) {
            throw new RuntimeException("Product code already exists: " + request.getProductCode());
        }

        LoanProduct product = new LoanProduct();
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setProductDescription(request.getProductDescription());
        product.setLoanType(request.getLoanType());
        product.setInterestType(request.getInterestType());
        product.setInterestCalculationMethod(request.getInterestCalculationMethod());
        product.setCompoundingFrequency(request.getCompoundingFrequency());
        product.setMinInterestRate(request.getMinInterestRate());
        product.setMaxInterestRate(request.getMaxInterestRate());
        product.setDefaultInterestRate(request.getDefaultInterestRate());
        product.setMinLoanAmount(request.getMinLoanAmount());
        product.setMaxLoanAmount(request.getMaxLoanAmount());
        product.setMinTenureMonths(request.getMinTenureMonths());
        product.setMaxTenureMonths(request.getMaxTenureMonths());
        product.setRepaymentFrequency(request.getRepaymentFrequency());
        product.setGracePeriodDays(request.getGracePeriodDays());
        product.setLatePaymentFee(request.getLatePaymentFee());
        product.setLatePaymentFeeType(request.getLatePaymentFeeType());
        product.setEarlyPaymentPenalty(request.getEarlyPaymentPenalty());
        product.setEarlyPaymentPenaltyType(request.getEarlyPaymentPenaltyType());
        product.setProcessingFee(request.getProcessingFee());
        product.setProcessingFeeType(request.getProcessingFeeType());
        product.setRequiresCollateral(request.getRequiresCollateral());
        product.setCollateralTypes(request.getCollateralTypes());
        product.setMinCreditScore(request.getMinCreditScore());
        product.setMaxCreditScore(request.getMaxCreditScore());
        product.setMinMonthlyIncome(request.getMinMonthlyIncome());
        product.setMaxDebtToIncomeRatio(request.getMaxDebtToIncomeRatio());
        product.setIslamicStructure(request.getIslamicStructure());
        product.setRiskCategory(request.getRiskCategory());
        product.setIsActive(request.getIsActive());
        product.setIsDigitalOnly(request.getIsDigitalOnly());
        product.setRequiresGuarantor(request.getRequiresGuarantor());
        product.setMaxGuarantors(request.getMaxGuarantors());
        product.setApprovalWorkflow(request.getApprovalWorkflow());
        product.setRequiredDocuments(request.getRequiredDocuments());
        product.setTermsAndConditions(request.getTermsAndConditions());
        product.setCreatedBy(request.getCreatedBy());
        product.setUpdatedBy(request.getUpdatedBy());

        return loanProductRepository.save(product);
    }

    public List<LoanProduct> getAllLoanProducts(String loanType, Boolean isActive) {
        if (loanType != null && isActive != null) {
            return loanProductRepository.findByLoanTypeAndIsActiveTrue(loanType);
        } else if (loanType != null) {
            return loanProductRepository.findByLoanTypeAndIsActiveTrue(loanType);
        } else if (isActive != null && isActive) {
            return loanProductRepository.findByIsActiveTrue();
        } else {
            return loanProductRepository.findAll();
        }
    }

    public LoanProduct getLoanProduct(UUID productId) {
        return loanProductRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Loan product not found"));
    }

    public LoanProduct getLoanProductByCode(String productCode) {
        return loanProductRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Loan product not found"));
    }

    public LoanProduct updateLoanProduct(UUID productId, LoanProductRequest request) {
        LoanProduct product = getLoanProduct(productId);
        
        // Check if product code is being changed and if it already exists
        if (!product.getProductCode().equals(request.getProductCode()) && 
            loanProductRepository.findByProductCode(request.getProductCode()).isPresent()) {
            throw new RuntimeException("Product code already exists: " + request.getProductCode());
        }

        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setProductDescription(request.getProductDescription());
        product.setLoanType(request.getLoanType());
        product.setInterestType(request.getInterestType());
        product.setInterestCalculationMethod(request.getInterestCalculationMethod());
        product.setCompoundingFrequency(request.getCompoundingFrequency());
        product.setMinInterestRate(request.getMinInterestRate());
        product.setMaxInterestRate(request.getMaxInterestRate());
        product.setDefaultInterestRate(request.getDefaultInterestRate());
        product.setMinLoanAmount(request.getMinLoanAmount());
        product.setMaxLoanAmount(request.getMaxLoanAmount());
        product.setMinTenureMonths(request.getMinTenureMonths());
        product.setMaxTenureMonths(request.getMaxTenureMonths());
        product.setRepaymentFrequency(request.getRepaymentFrequency());
        product.setGracePeriodDays(request.getGracePeriodDays());
        product.setLatePaymentFee(request.getLatePaymentFee());
        product.setLatePaymentFeeType(request.getLatePaymentFeeType());
        product.setEarlyPaymentPenalty(request.getEarlyPaymentPenalty());
        product.setEarlyPaymentPenaltyType(request.getEarlyPaymentPenaltyType());
        product.setProcessingFee(request.getProcessingFee());
        product.setProcessingFeeType(request.getProcessingFeeType());
        product.setRequiresCollateral(request.getRequiresCollateral());
        product.setCollateralTypes(request.getCollateralTypes());
        product.setMinCreditScore(request.getMinCreditScore());
        product.setMaxCreditScore(request.getMaxCreditScore());
        product.setMinMonthlyIncome(request.getMinMonthlyIncome());
        product.setMaxDebtToIncomeRatio(request.getMaxDebtToIncomeRatio());
        product.setIslamicStructure(request.getIslamicStructure());
        product.setRiskCategory(request.getRiskCategory());
        product.setIsActive(request.getIsActive());
        product.setIsDigitalOnly(request.getIsDigitalOnly());
        product.setRequiresGuarantor(request.getRequiresGuarantor());
        product.setMaxGuarantors(request.getMaxGuarantors());
        product.setApprovalWorkflow(request.getApprovalWorkflow());
        product.setRequiredDocuments(request.getRequiredDocuments());
        product.setTermsAndConditions(request.getTermsAndConditions());
        product.setUpdatedBy(request.getUpdatedBy());

        return loanProductRepository.save(product);
    }

    public void deleteLoanProduct(UUID productId) {
        LoanProduct product = getLoanProduct(productId);
        loanProductRepository.delete(product);
    }

    public LoanProduct activateLoanProduct(UUID productId) {
        LoanProduct product = getLoanProduct(productId);
        product.setIsActive(true);
        return loanProductRepository.save(product);
    }

    public LoanProduct deactivateLoanProduct(UUID productId) {
        LoanProduct product = getLoanProduct(productId);
        product.setIsActive(false);
        return loanProductRepository.save(product);
    }

    public List<LoanProduct> getEligibleProducts(String loanType, String amount, String creditScore) {
        BigDecimal loanAmount = new BigDecimal(amount);
        Integer creditScoreInt = Integer.parseInt(creditScore);
        
        return loanProductRepository.findEligibleProducts(loanType, loanAmount, creditScoreInt);
    }

    public List<LoanProduct> getProductsByRiskCategory(String riskCategory) {
        return loanProductRepository.findByRiskCategoryAndIsActiveTrue(riskCategory);
    }

    public List<LoanProduct> getProductsByCollateralRequirement(Boolean requiresCollateral) {
        return loanProductRepository.findByCollateralRequirement(requiresCollateral);
    }

    public List<LoanProduct> getProductsByGuarantorRequirement(Boolean requiresGuarantor) {
        return loanProductRepository.findByGuarantorRequirement(requiresGuarantor);
    }

    public List<LoanProduct> getProductsByIslamicStructure(String islamicStructure) {
        return loanProductRepository.findByIslamicStructure(islamicStructure);
    }

    public List<LoanProduct> getProductsOrderedByInterestRate() {
        return loanProductRepository.findAllActiveOrderByInterestRate();
    }

    public List<LoanProduct> getProductsByLoanTypeOrderedByInterestRate(String loanType) {
        return loanProductRepository.findByLoanTypeOrderByInterestRate(loanType);
    }

    public Long getActiveProductCount() {
        return loanProductRepository.countActiveProducts();
    }

    public List<Object[]> getProductCountByLoanType() {
        return loanProductRepository.countProductsByLoanType();
    }
}
