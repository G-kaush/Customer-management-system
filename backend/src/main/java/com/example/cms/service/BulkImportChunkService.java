package com.example.cms.service;

import com.example.cms.entity.Customer;
import com.example.cms.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class BulkImportChunkService {

    private final CustomerRepository customerRepository;

    public BulkImportChunkService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public BulkChunkResult upsertMandatoryFields(List<BulkCustomerRow> rows) {
        long created = 0;
        long updated = 0;
        long failed = 0;

        Map<String, BulkCustomerRow> uniqueRowsByNic = new HashMap<String, BulkCustomerRow>();
        for (BulkCustomerRow row : rows) {
            if (row.getName() == null || row.getName().trim().isEmpty() || row.getDateOfBirth() == null
                    || row.getNicNumber() == null || row.getNicNumber().trim().isEmpty()) {
                failed++;
                continue;
            }

            String nic = row.getNicNumber().trim();
            if (uniqueRowsByNic.containsKey(nic)) {
                failed++;
            }
            uniqueRowsByNic.put(nic, row);
        }

        Set<String> nicNumbers = new HashSet<String>(uniqueRowsByNic.keySet());

        List<Customer> existingCustomers = customerRepository.findByNicNumberIn(nicNumbers);
        Map<String, Customer> existingByNic = new HashMap<String, Customer>();
        for (Customer customer : existingCustomers) {
            existingByNic.put(customer.getNicNumber(), customer);
        }
        List<Customer> toSave = new ArrayList<Customer>();

        for (BulkCustomerRow row : uniqueRowsByNic.values()) {
            String nic = row.getNicNumber().trim();
            Customer customer = existingByNic.get(nic);
            if (customer == null) {
                customer = new Customer();
                customer.setNicNumber(nic);
                created++;
            } else {
                updated++;
            }

            customer.setName(row.getName().trim());
            customer.setDateOfBirth(row.getDateOfBirth());
            toSave.add(customer);
        }

        if (!toSave.isEmpty()) {
            customerRepository.saveAll(toSave);
        }

        return new BulkChunkResult(created, updated, failed);
    }
}
