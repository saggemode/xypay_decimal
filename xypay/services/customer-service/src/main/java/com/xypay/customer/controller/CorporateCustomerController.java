package com.xypay.customer.controller;

import com.xypay.common.dto.ApiResponse;
import com.xypay.common.dto.AuthorizedSignatoryDTO;
import com.xypay.common.dto.CorporateCustomerDTO;
import com.xypay.common.entity.CorporateCustomer;
import com.xypay.customer.service.CorporateCustomerService;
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
@RequestMapping("/api/v1/corporate-customers")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class CorporateCustomerController {

    private final CorporateCustomerService corporateCustomerService;

    @PostMapping
    public ResponseEntity<ApiResponse<CorporateCustomerDTO>> createCorporateCustomer(@Valid @RequestBody CorporateCustomerDTO corporateCustomerDTO) {
        log.info("Creating new corporate customer: {}", corporateCustomerDTO.getCompanyName());
        ApiResponse<CorporateCustomerDTO> response = corporateCustomerService.createCorporateCustomer(corporateCustomerDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{corporateCustomerId}")
    public ResponseEntity<ApiResponse<CorporateCustomerDTO>> getCorporateCustomerById(@PathVariable UUID corporateCustomerId) {
        log.info("Retrieving corporate customer with ID: {}", corporateCustomerId);
        ApiResponse<CorporateCustomerDTO> response = corporateCustomerService.getCorporateCustomerById(corporateCustomerId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping("/registration/{registrationNumber}")
    public ResponseEntity<ApiResponse<CorporateCustomerDTO>> getCorporateCustomerByRegistrationNumber(@PathVariable String registrationNumber) {
        log.info("Retrieving corporate customer with registration number: {}", registrationNumber);
        ApiResponse<CorporateCustomerDTO> response = corporateCustomerService.getCorporateCustomerByRegistrationNumber(registrationNumber);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @PutMapping("/{corporateCustomerId}")
    public ResponseEntity<ApiResponse<CorporateCustomerDTO>> updateCorporateCustomer(@PathVariable UUID corporateCustomerId, 
                                                                                    @Valid @RequestBody CorporateCustomerDTO corporateCustomerDTO) {
        log.info("Updating corporate customer with ID: {}", corporateCustomerId);
        ApiResponse<CorporateCustomerDTO> response = corporateCustomerService.updateCorporateCustomer(corporateCustomerId, corporateCustomerDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @DeleteMapping("/{corporateCustomerId}")
    public ResponseEntity<ApiResponse<Void>> deleteCorporateCustomer(@PathVariable UUID corporateCustomerId) {
        log.info("Deleting corporate customer with ID: {}", corporateCustomerId);
        ApiResponse<Void> response = corporateCustomerService.deleteCorporateCustomer(corporateCustomerId);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CorporateCustomerDTO>>> getAllCorporateCustomers(Pageable pageable) {
        log.info("Retrieving all corporate customers with pagination");
        ApiResponse<Page<CorporateCustomerDTO>> response = corporateCustomerService.getAllCorporateCustomers(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<CorporateCustomerDTO>>> searchCorporateCustomers(@RequestParam String searchTerm, 
                                                                                          Pageable pageable) {
        log.info("Searching corporate customers with term: {}", searchTerm);
        ApiResponse<Page<CorporateCustomerDTO>> response = corporateCustomerService.searchCorporateCustomers(searchTerm, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<CorporateCustomerDTO>>> getCorporateCustomersByStatus(@PathVariable CorporateCustomer.CorporateStatus status) {
        log.info("Retrieving corporate customers with status: {}", status);
        ApiResponse<List<CorporateCustomerDTO>> response = corporateCustomerService.getCorporateCustomersByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/kyc-status/{kycStatus}")
    public ResponseEntity<ApiResponse<List<CorporateCustomerDTO>>> getCorporateCustomersByKycStatus(@PathVariable CorporateCustomer.KYCStatus kycStatus) {
        log.info("Retrieving corporate customers with KYC status: {}", kycStatus);
        ApiResponse<List<CorporateCustomerDTO>> response = corporateCustomerService.getCorporateCustomersByKycStatus(kycStatus);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{corporateCustomerId}/status")
    public ResponseEntity<ApiResponse<CorporateCustomerDTO>> updateCorporateCustomerStatus(@PathVariable UUID corporateCustomerId, 
                                                                                         @RequestParam CorporateCustomer.CorporateStatus newStatus) {
        log.info("Updating corporate customer status for ID: {} to {}", corporateCustomerId, newStatus);
        ApiResponse<CorporateCustomerDTO> response = corporateCustomerService.updateCorporateCustomerStatus(corporateCustomerId, newStatus);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // Authorized Signatory Management
    @PostMapping("/{corporateCustomerId}/signatories")
    public ResponseEntity<ApiResponse<AuthorizedSignatoryDTO>> addAuthorizedSignatory(@PathVariable UUID corporateCustomerId, 
                                                                                     @Valid @RequestBody AuthorizedSignatoryDTO signatoryDTO) {
        log.info("Adding authorized signatory for corporate customer: {}", corporateCustomerId);
        ApiResponse<AuthorizedSignatoryDTO> response = corporateCustomerService.addAuthorizedSignatory(corporateCustomerId, signatoryDTO);
        return ResponseEntity.status(response.isSuccess() ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @GetMapping("/{corporateCustomerId}/signatories")
    public ResponseEntity<ApiResponse<List<AuthorizedSignatoryDTO>>> getAuthorizedSignatories(@PathVariable UUID corporateCustomerId) {
        log.info("Retrieving authorized signatories for corporate customer: {}", corporateCustomerId);
        ApiResponse<List<AuthorizedSignatoryDTO>> response = corporateCustomerService.getAuthorizedSignatories(corporateCustomerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Corporate Customer Service is healthy");
    }
}
