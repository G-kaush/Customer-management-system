package com.example.cms.controller;

import com.example.cms.dto.CustomerResponse;
import com.example.cms.service.BulkImportService;
import com.example.cms.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private BulkImportService bulkImportService;

    @Test
    void getCustomer_shouldReturnCustomer() throws Exception {
        CustomerResponse response = new CustomerResponse();
        response.setId(1L);
        response.setName("Jane Doe");
        response.setDateOfBirth(LocalDate.of(1995, 3, 20));
        response.setNicNumber("955555555V");

        Mockito.when(customerService.getCustomer(1L)).thenReturn(response);

        mockMvc.perform(get("/api/customers/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.nicNumber").value("955555555V"));
    }
}
