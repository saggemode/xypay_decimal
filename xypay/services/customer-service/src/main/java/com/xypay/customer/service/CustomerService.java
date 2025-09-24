package com.xypay.customer.service;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.CustomerDTO;
import com.xypay.common.entity.Customer;
import com.xypay.common.entity.CustomerLifecycleEvent;
import com.xypay.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerLifecycleService lifecycleService;

    public ApiResponse<CustomerDTO> createCustomer(CustomerDTO customerDTO) {
        try {
            log.info("Creating new customer with email: {}", customerDTO.getEmail());
            
            // Check if customer already exists
            if (customerRepository.findByEmail(customerDTO.getEmail()).isPresent()) {
                return ApiResponse.error("Customer with email already exists", "CUSTOMER_EXISTS");
            }
            
            if (customerRepository.findByPhoneNumber(customerDTO.getPhoneNumber()).isPresent()) {
                return ApiResponse.error("Customer with phone number already exists", "PHONE_EXISTS");
            }

            Customer customer = mapToEntity(customerDTO);
            customer.setStatus(Customer.CustomerStatus.ACTIVE);
            customer.setKycStatus(Customer.KYCStatus.PENDING);
            customer.setCreatedAt(LocalDateTime.now());
            
            Customer savedCustomer = customerRepository.save(customer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                savedCustomer.getId(), 
                null, 
                CustomerLifecycleEvent.EventType.CUSTOMER_REGISTERED,
                "Customer registered successfully",
                null,
                savedCustomer.getStatus().name(),
                "SYSTEM",
                "Customer registration",
                false,
                false
            );
            
            CustomerDTO responseDTO = mapToDTO(savedCustomer);
            return ApiResponse.success(responseDTO, "Customer created successfully");
            
        } catch (Exception e) {
            log.error("Error creating customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to create customer: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerDTO> getCustomerById(UUID customerId) {
        try {
            Optional<Customer> customer = customerRepository.findById(customerId);
            if (customer.isEmpty() || customer.get().getIsDeleted()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }
            
            CustomerDTO customerDTO = mapToDTO(customer.get());
            return ApiResponse.success(customerDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customer: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerDTO> getCustomerByEmail(String email) {
        try {
            Optional<Customer> customer = customerRepository.findActiveByEmail(email);
            if (customer.isEmpty()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }
            
            CustomerDTO customerDTO = mapToDTO(customer.get());
            return ApiResponse.success(customerDTO);
            
        } catch (Exception e) {
            log.error("Error retrieving customer by email: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customer: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerDTO> updateCustomer(UUID customerId, CustomerDTO customerDTO) {
        try {
            Optional<Customer> existingCustomer = customerRepository.findById(customerId);
            if (existingCustomer.isEmpty() || existingCustomer.get().getIsDeleted()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }

            Customer customer = existingCustomer.get();
            String previousStatus = customer.getStatus().name();
            
            // Update fields
            updateCustomerFields(customer, customerDTO);
            customer.setUpdatedAt(LocalDateTime.now());
            
            Customer savedCustomer = customerRepository.save(customer);
            
            // Record lifecycle event if status changed
            if (!previousStatus.equals(savedCustomer.getStatus().name())) {
                lifecycleService.recordEvent(
                    savedCustomer.getId(),
                    null,
                    CustomerLifecycleEvent.EventType.STATUS_CHANGED,
                    "Customer status updated",
                    previousStatus,
                    savedCustomer.getStatus().name(),
                    "SYSTEM",
                    "Status update",
                    false,
                    false
                );
            }
            
            CustomerDTO responseDTO = mapToDTO(savedCustomer);
            return ApiResponse.success(responseDTO, "Customer updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update customer: " + e.getMessage());
        }
    }

    public ApiResponse<Void> deleteCustomer(UUID customerId) {
        try {
            Optional<Customer> customer = customerRepository.findById(customerId);
            if (customer.isEmpty() || customer.get().getIsDeleted()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }

            Customer existingCustomer = customer.get();
            existingCustomer.setIsDeleted(true);
            existingCustomer.setStatus(Customer.CustomerStatus.CLOSED);
            existingCustomer.setUpdatedAt(LocalDateTime.now());
            
            customerRepository.save(existingCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                existingCustomer.getId(),
                null,
                CustomerLifecycleEvent.EventType.CLOSED,
                "Customer account closed",
                existingCustomer.getStatus().name(),
                "CLOSED",
                "SYSTEM",
                "Account closure",
                false,
                false
            );
            
            return ApiResponse.success(null, "Customer deleted successfully");
            
        } catch (Exception e) {
            log.error("Error deleting customer: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to delete customer: " + e.getMessage());
        }
    }

    public ApiResponse<Page<CustomerDTO>> getAllCustomers(Pageable pageable) {
        try {
            Page<Customer> customers = customerRepository.findAll(pageable);
            Page<CustomerDTO> customerDTOs = customers.map(this::mapToDTO);
            return ApiResponse.success(customerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving customers: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customers: " + e.getMessage());
        }
    }

    public ApiResponse<Page<CustomerDTO>> searchCustomers(String searchTerm, Pageable pageable) {
        try {
            Page<Customer> customers = customerRepository.searchCustomers(searchTerm, pageable);
            Page<CustomerDTO> customerDTOs = customers.map(this::mapToDTO);
            return ApiResponse.success(customerDTOs);
            
        } catch (Exception e) {
            log.error("Error searching customers: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to search customers: " + e.getMessage());
        }
    }

    public ApiResponse<List<CustomerDTO>> getCustomersByStatus(Customer.CustomerStatus status) {
        try {
            List<Customer> customers = customerRepository.findByStatus(status);
            List<CustomerDTO> customerDTOs = customers.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(customerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving customers by status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customers: " + e.getMessage());
        }
    }

    public ApiResponse<List<CustomerDTO>> getCustomersByKycStatus(Customer.KYCStatus kycStatus) {
        try {
            List<Customer> customers = customerRepository.findByKycStatus(kycStatus);
            List<CustomerDTO> customerDTOs = customers.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
            return ApiResponse.success(customerDTOs);
            
        } catch (Exception e) {
            log.error("Error retrieving customers by KYC status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to retrieve customers: " + e.getMessage());
        }
    }

    public ApiResponse<CustomerDTO> updateCustomerStatus(UUID customerId, Customer.CustomerStatus newStatus) {
        try {
            Optional<Customer> customer = customerRepository.findById(customerId);
            if (customer.isEmpty() || customer.get().getIsDeleted()) {
                return ApiResponse.error("Customer not found", "CUSTOMER_NOT_FOUND");
            }

            Customer existingCustomer = customer.get();
            String previousStatus = existingCustomer.getStatus().name();
            existingCustomer.setStatus(newStatus);
            existingCustomer.setUpdatedAt(LocalDateTime.now());
            
            Customer savedCustomer = customerRepository.save(existingCustomer);
            
            // Record lifecycle event
            lifecycleService.recordEvent(
                savedCustomer.getId(),
                null,
                CustomerLifecycleEvent.EventType.STATUS_CHANGED,
                "Customer status updated to " + newStatus.name(),
                previousStatus,
                newStatus.name(),
                "SYSTEM",
                "Status update",
                false,
                false
            );
            
            CustomerDTO responseDTO = mapToDTO(savedCustomer);
            return ApiResponse.success(responseDTO, "Customer status updated successfully");
            
        } catch (Exception e) {
            log.error("Error updating customer status: {}", e.getMessage(), e);
            return ApiResponse.error("Failed to update customer status: " + e.getMessage());
        }
    }

    // Helper methods
    private Customer mapToEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhoneNumber(dto.getPhoneNumber());
        customer.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null) {
            customer.setGender(Customer.Gender.valueOf(dto.getGender()));
        }
        customer.setAddress(dto.getAddress());
        customer.setCity(dto.getCity());
        customer.setState(dto.getState());
        customer.setCountry(dto.getCountry());
        customer.setPostalCode(dto.getPostalCode());
        customer.setCustomerType(dto.getCustomerType());
        customer.setOccupation(dto.getOccupation());
        customer.setAnnualIncome(dto.getAnnualIncome());
        customer.setSourceOfFunds(dto.getSourceOfFunds());
        customer.setPreferredLanguage(dto.getPreferredLanguage());
        customer.setMarketingConsent(dto.getMarketingConsent());
        customer.setDataProcessingConsent(dto.getDataProcessingConsent());
        customer.setProfileImageUrl(dto.getProfileImageUrl());
        customer.setNotes(dto.getNotes());
        return customer;
    }

    private CustomerDTO mapToDTO(Customer customer) {
        return CustomerDTO.builder()
            .id(customer.getId().toString())
            .firstName(customer.getFirstName())
            .lastName(customer.getLastName())
            .email(customer.getEmail())
            .phoneNumber(customer.getPhoneNumber())
            .dateOfBirth(customer.getDateOfBirth())
            .gender(customer.getGender() != null ? customer.getGender().name() : null)
            .address(customer.getAddress())
            .city(customer.getCity())
            .state(customer.getState())
            .country(customer.getCountry())
            .postalCode(customer.getPostalCode())
            .status(customer.getStatus().name())
            .kycStatus(customer.getKycStatus().name())
            .kycVerifiedAt(customer.getKycVerifiedAt())
            .kycVerifiedBy(customer.getKycVerifiedBy())
            .riskRating(customer.getRiskRating())
            .customerType(customer.getCustomerType())
            .occupation(customer.getOccupation())
            .annualIncome(customer.getAnnualIncome())
            .sourceOfFunds(customer.getSourceOfFunds())
            .preferredLanguage(customer.getPreferredLanguage())
            .marketingConsent(customer.getMarketingConsent())
            .dataProcessingConsent(customer.getDataProcessingConsent())
            .lastLoginAt(customer.getLastLoginAt())
            .profileImageUrl(customer.getProfileImageUrl())
            .notes(customer.getNotes())
            .createdAt(customer.getCreatedAt())
            .updatedAt(customer.getUpdatedAt())
            .build();
    }

    private void updateCustomerFields(Customer customer, CustomerDTO dto) {
        if (dto.getFirstName() != null) customer.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) customer.setLastName(dto.getLastName());
        if (dto.getPhoneNumber() != null) customer.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getDateOfBirth() != null) customer.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null) customer.setGender(Customer.Gender.valueOf(dto.getGender()));
        if (dto.getAddress() != null) customer.setAddress(dto.getAddress());
        if (dto.getCity() != null) customer.setCity(dto.getCity());
        if (dto.getState() != null) customer.setState(dto.getState());
        if (dto.getCountry() != null) customer.setCountry(dto.getCountry());
        if (dto.getPostalCode() != null) customer.setPostalCode(dto.getPostalCode());
        if (dto.getOccupation() != null) customer.setOccupation(dto.getOccupation());
        if (dto.getAnnualIncome() != null) customer.setAnnualIncome(dto.getAnnualIncome());
        if (dto.getSourceOfFunds() != null) customer.setSourceOfFunds(dto.getSourceOfFunds());
        if (dto.getPreferredLanguage() != null) customer.setPreferredLanguage(dto.getPreferredLanguage());
        if (dto.getMarketingConsent() != null) customer.setMarketingConsent(dto.getMarketingConsent());
        if (dto.getDataProcessingConsent() != null) customer.setDataProcessingConsent(dto.getDataProcessingConsent());
        if (dto.getProfileImageUrl() != null) customer.setProfileImageUrl(dto.getProfileImageUrl());
        if (dto.getNotes() != null) customer.setNotes(dto.getNotes());
    }
}
