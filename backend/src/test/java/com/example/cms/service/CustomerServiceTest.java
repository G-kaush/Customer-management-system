package com.example.cms.service;

import com.example.cms.dto.CustomerRequest;
import com.example.cms.dto.CustomerResponse;
import com.example.cms.entity.Customer;
import com.example.cms.exception.BadRequestException;
import com.example.cms.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private MasterDataService masterDataService;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest request;

    @BeforeEach
    void setup() {
        request = new CustomerRequest();
        request.setName("John Doe");
        request.setDateOfBirth(LocalDate.of(1990, 1, 1));
        request.setNicNumber("901234567V");
        request.setMobileNumbers(Collections.singletonList("0771234567"));
    }

    @Test
    void createCustomer_shouldCreateSuccessfully() {
        when(customerRepository.findByNicNumber("901234567V")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);
            return customer;
        });

        CustomerResponse response = customerService.createCustomer(request);

        assertEquals("John Doe", response.getName());
        assertEquals("901234567V", response.getNicNumber());
        assertEquals(1, response.getMobileNumbers().size());
    }

    @Test
    void createCustomer_shouldFailWhenNicAlreadyExists() {
        when(customerRepository.findByNicNumber("901234567V")).thenReturn(Optional.of(new Customer()));

        assertThrows(BadRequestException.class, () -> customerService.createCustomer(request));
    }
}
