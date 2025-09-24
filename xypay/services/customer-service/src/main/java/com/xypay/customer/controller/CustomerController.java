package com.xypay.customer.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.CustomerDTO;
import com.xypay.common.entity.Customer;
import com.xypay.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerDTO>> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        log.info("Creating new customer with email: {}", customerDTO.getEmail());
        ApiResponse<CustomerDTO> response = customerService.createCustomer(customerDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerById(@PathVariable UUID customerId) {
        log.info("Retrieving customer with ID: {}", customerId);
        ApiResponse<CustomerDTO> response = customerService.getCustomerById(customerId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<CustomerDTO>> getCustomerByEmail(@PathVariable String email) {
        log.info("Retrieving customer with email: {}", email);
        ApiResponse<CustomerDTO> response = customerService.getCustomerByEmail(email);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateCustomer(@PathVariable UUID customerId, 
                                                                 @Valid @RequestBody CustomerDTO customerDTO) {
        log.info("Updating customer with ID: {}", customerId);
        ApiResponse<CustomerDTO> response = customerService.updateCustomer(customerId, customerDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(@PathVariable UUID customerId) {
        log.info("Deleting customer with ID: {}", customerId);
        ApiResponse<Void> response = customerService.deleteCustomer(customerId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CustomerDTO>>> getAllCustomers(Pageable pageable) {
        log.info("Retrieving all customers with pagination");
        ApiResponse<Page<CustomerDTO>> response = customerService.getAllCustomers(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<CustomerDTO>>> searchCustomers(@RequestParam String searchTerm, 
                                                                        Pageable pageable) {
        log.info("Searching customers with term: {}", searchTerm);
        ApiResponse<Page<CustomerDTO>> response = customerService.searchCustomers(searchTerm, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getCustomersByStatus(@PathVariable Customer.CustomerStatus status) {
        log.info("Retrieving customers with status: {}", status);
        ApiResponse<List<CustomerDTO>> response = customerService.getCustomersByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/kyc-status/{kycStatus}")
    public ResponseEntity<ApiResponse<List<CustomerDTO>>> getCustomersByKycStatus(@PathVariable Customer.KYCStatus kycStatus) {
        log.info("Retrieving customers with KYC status: {}", kycStatus);
        ApiResponse<List<CustomerDTO>> response = customerService.getCustomersByKycStatus(kycStatus);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerId}/status")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateCustomerStatus(@PathVariable UUID customerId, 
                                                                       @RequestParam Customer.CustomerStatus newStatus) {
        log.info("Updating customer status for ID: {} to {}", customerId, newStatus);
        ApiResponse<CustomerDTO> response = customerService.updateCustomerStatus(customerId, newStatus);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Customer Service is healthy");
    }
}
