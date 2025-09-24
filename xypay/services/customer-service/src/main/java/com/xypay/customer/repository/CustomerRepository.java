package com.xypay.customer.repository;

import com.xypay.common.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    
    // Basic queries
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    List<Customer> findByStatus(Customer.CustomerStatus status);
    List<Customer> findByKycStatus(Customer.KYCStatus kycStatus);
    List<Customer> findByCustomerType(String customerType);
    
    // Advanced queries
    @Query("SELECT c FROM Customer c WHERE c.email = :email AND c.isDeleted = false")
    Optional<Customer> findActiveByEmail(@Param("email") String email);
    
    @Query("SELECT c FROM Customer c WHERE c.phoneNumber = :phoneNumber AND c.isDeleted = false")
    Optional<Customer> findActiveByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    @Query("SELECT c FROM Customer c WHERE c.status = :status AND c.isDeleted = false")
    Page<Customer> findActiveByStatus(@Param("status") Customer.CustomerStatus status, Pageable pageable);
    
    @Query("SELECT c FROM Customer c WHERE c.kycStatus = :kycStatus AND c.isDeleted = false")
    Page<Customer> findActiveByKycStatus(@Param("kycStatus") Customer.KYCStatus kycStatus, Pageable pageable);
    
    @Query("SELECT c FROM Customer c WHERE c.riskRating = :riskRating AND c.isDeleted = false")
    List<Customer> findByRiskRating(@Param("riskRating") String riskRating);
    
    @Query("SELECT c FROM Customer c WHERE c.lastLoginAt < :date AND c.isDeleted = false")
    List<Customer> findInactiveCustomers(@Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM Customer c WHERE c.createdAt BETWEEN :startDate AND :endDate AND c.isDeleted = false")
    Page<Customer> findCustomersByRegistrationDateRange(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
    
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.phoneNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "AND c.isDeleted = false")
    Page<Customer> searchCustomers(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.status = :status AND c.isDeleted = false")
    Long countByStatus(@Param("status") Customer.CustomerStatus status);
    
    @Query("SELECT COUNT(c) FROM Customer c WHERE c.kycStatus = :kycStatus AND c.isDeleted = false")
    Long countByKycStatus(@Param("kycStatus") Customer.KYCStatus kycStatus);
    
    @Query("SELECT c FROM Customer c WHERE c.customerType = :customerType AND c.isDeleted = false")
    Page<Customer> findByCustomerType(@Param("customerType") String customerType, Pageable pageable);
    
    // Compliance queries
    @Query("SELECT c FROM Customer c WHERE c.kycStatus = 'PENDING' AND c.createdAt < :date AND c.isDeleted = false")
    List<Customer> findPendingKycOlderThan(@Param("date") LocalDateTime date);
    
    @Query("SELECT c FROM Customer c WHERE c.riskRating IN :riskRatings AND c.isDeleted = false")
    List<Customer> findByRiskRatings(@Param("riskRatings") List<String> riskRatings);
}
