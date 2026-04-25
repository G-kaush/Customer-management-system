package com.example.cms.dto;

import java.time.LocalDate;

public class CustomerTableResponse {

    private Long id;
    private String name;
    private LocalDate dateOfBirth;
    private String nicNumber;

    public CustomerTableResponse(Long id, String name, LocalDate dateOfBirth, String nicNumber) {
        this.id = id;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.nicNumber = nicNumber;
    }

    public Long getId() {
        return id;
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
