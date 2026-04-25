package com.example.cms.service;

import java.time.LocalDate;

public class BulkCustomerRow {

    private final String name;
    private final LocalDate dateOfBirth;
    private final String nicNumber;

    public BulkCustomerRow(String name, LocalDate dateOfBirth, String nicNumber) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.nicNumber = nicNumber;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getNicNumber() {
        return nicNumber;
    }
}
