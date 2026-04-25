package com.example.cms.controller;

import com.example.cms.dto.*;
import com.example.cms.service.BulkImportService;
import com.example.cms.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/customers")
@Validated
public class CustomerController {

    private final CustomerService customerService;
    private final BulkImportService bulkImportService;

    public CustomerController(CustomerService customerService, BulkImportService bulkImportService) {
        this.customerService = customerService;
        this.bulkImportService = bulkImportService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Long id,
                                                           @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomer(id));
    }

    @GetMapping
    public ResponseEntity<Page<CustomerTableResponse>> listCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(customerService.listCustomers(page, size, search));
    }

    @PostMapping(value = "/bulk-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BulkImportStartResponse> uploadBulkFile(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.accepted().body(bulkImportService.startImport(file));
    }

    @GetMapping("/bulk-upload/{jobId}")
    public ResponseEntity<BulkImportStatusResponse> getBulkJobStatus(@PathVariable String jobId) {
        return ResponseEntity.ok(bulkImportService.getStatus(jobId));
    }
}
