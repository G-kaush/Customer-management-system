package com.example.cms.service;

import com.example.cms.entity.Customer;
import com.example.cms.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BulkImportChunkServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private BulkImportChunkService bulkImportChunkService;

    @Test
    void upsertMandatoryFields_shouldCountCreatedAndUpdated() {
        Customer existing = new Customer();
        existing.setNicNumber("NIC-2");

        when(customerRepository.findByNicNumberIn(anyCollection())).thenReturn(Collections.singletonList(existing));

        BulkCustomerRow row1 = new BulkCustomerRow("Alice", LocalDate.of(1991, 2, 3), "NIC-1");
        BulkCustomerRow row2 = new BulkCustomerRow("Bob", LocalDate.of(1992, 4, 5), "NIC-2");

        BulkChunkResult result = bulkImportChunkService.upsertMandatoryFields(Arrays.asList(row1, row2));

        assertEquals(1, result.getCreated());
        assertEquals(1, result.getUpdated());
        assertEquals(0, result.getFailed());
    }
}
