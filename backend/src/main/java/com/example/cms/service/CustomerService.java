package com.example.cms.service;

import com.example.cms.dto.*;
import com.example.cms.entity.City;
import com.example.cms.entity.Country;
import com.example.cms.entity.Customer;
import com.example.cms.entity.CustomerAddress;
import com.example.cms.entity.CustomerMobile;
import com.example.cms.exception.BadRequestException;
import com.example.cms.exception.NotFoundException;
import com.example.cms.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final MasterDataService masterDataService;

    public CustomerService(CustomerRepository customerRepository, MasterDataService masterDataService) {
        this.customerRepository = customerRepository;
        this.masterDataService = masterDataService;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        String nic = normalize(request.getNicNumber());
        if (customerRepository.findByNicNumber(nic).isPresent()) {
            throw new BadRequestException("NIC number already exists");
        }

        Customer customer = new Customer();
        applyRequest(customer, request, nic);

        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findDetailedById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found for id: " + id));

        String nic = normalize(request.getNicNumber());
        if (customerRepository.existsByNicNumberAndIdNot(nic, id)) {
            throw new BadRequestException("NIC number already exists");
        }

        applyRequest(customer, request, nic);

        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        Customer customer = customerRepository.findDetailedById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found for id: " + id));
        return mapToResponse(customer);
    }

    @Transactional(readOnly = true)
    public Page<CustomerTableResponse> listCustomers(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        String keyword = normalize(search);
        if (keyword.isEmpty()) {
            keyword = null;
        }

        return customerRepository.search(keyword, pageable)
                .map(customer -> new CustomerTableResponse(
                        customer.getId(),
                        customer.getName(),
                        customer.getDateOfBirth(),
                        customer.getNicNumber()
                ));
    }

    private void applyRequest(Customer customer, CustomerRequest request, String normalizedNic) {
        customer.setName(request.getName().trim());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setNicNumber(normalizedNic);

        setMobileNumbers(customer, request.getMobileNumbers());
        setAddresses(customer, request.getAddresses());
        setFamilyMembers(customer, request.getFamilyMemberNics(), normalizedNic);
    }

    private void setMobileNumbers(Customer customer, List<String> mobileNumbers) {
        customer.getMobileNumbers().clear();

        if (mobileNumbers == null || mobileNumbers.isEmpty()) {
            return;
        }

        Set<String> uniqueNumbers = new LinkedHashSet<String>();
        for (String mobile : mobileNumbers) {
            String normalized = normalize(mobile);
            if (!normalized.isEmpty()) {
                uniqueNumbers.add(normalized);
            }
        }

        for (String mobile : uniqueNumbers) {
            CustomerMobile customerMobile = new CustomerMobile();
            customerMobile.setMobileNumber(mobile);
            customerMobile.setCustomer(customer);
            customer.getMobileNumbers().add(customerMobile);
        }
    }

    private void setAddresses(Customer customer, List<AddressRequest> addresses) {
        customer.getAddresses().clear();

        if (addresses == null || addresses.isEmpty()) {
            return;
        }

        Set<String> cityNames = new HashSet<String>();
        Set<String> countryNames = new HashSet<String>();

        for (AddressRequest address : addresses) {
            cityNames.add(address.getCity());
            countryNames.add(address.getCountry());
        }

        Map<String, City> cityMap = masterDataService.resolveCities(cityNames);
        Map<String, Country> countryMap = masterDataService.resolveCountries(countryNames);

        for (AddressRequest address : addresses) {
            String cityKey = masterDataService.normalize(address.getCity());
            String countryKey = masterDataService.normalize(address.getCountry());
            City city = cityMap.get(cityKey);
            Country country = countryMap.get(countryKey);

            if (city == null || country == null) {
                throw new BadRequestException("Invalid city or country for address");
            }

            CustomerAddress customerAddress = new CustomerAddress();
            customerAddress.setAddressLine1(address.getAddressLine1().trim());
            customerAddress.setAddressLine2(address.getAddressLine2() == null ? null : address.getAddressLine2().trim());
            customerAddress.setCity(city);
            customerAddress.setCountry(country);
            customerAddress.setCustomer(customer);
            customer.getAddresses().add(customerAddress);
        }
    }

    private void setFamilyMembers(Customer customer, Set<String> familyMemberNics, String customerNic) {
        customer.getFamilyMembers().clear();

        if (familyMemberNics == null || familyMemberNics.isEmpty()) {
            return;
        }

        Set<String> normalizedNics = familyMemberNics.stream()
                .map(this::normalize)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toSet());

        if (normalizedNics.contains(customerNic)) {
            throw new BadRequestException("A customer cannot be a family member of themselves");
        }

        List<Customer> members = customerRepository.findByNicNumberIn(normalizedNics);
        Set<String> foundNics = members.stream().map(Customer::getNicNumber).collect(Collectors.toSet());
        if (foundNics.size() != normalizedNics.size()) {
            throw new BadRequestException("Some family member NIC numbers do not exist in the system");
        }

        customer.getFamilyMembers().addAll(members);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setDateOfBirth(customer.getDateOfBirth());
        response.setNicNumber(customer.getNicNumber());

        List<String> mobiles = new ArrayList<String>();
        for (CustomerMobile mobile : customer.getMobileNumbers()) {
            mobiles.add(mobile.getMobileNumber());
        }
        response.setMobileNumbers(mobiles);

        List<AddressResponse> addressResponses = new ArrayList<AddressResponse>();
        for (CustomerAddress address : customer.getAddresses()) {
            AddressResponse dto = new AddressResponse();
            dto.setId(address.getId());
            dto.setAddressLine1(address.getAddressLine1());
            dto.setAddressLine2(address.getAddressLine2());
            dto.setCity(address.getCity().getName());
            dto.setCountry(address.getCountry().getName());
            addressResponses.add(dto);
        }
        response.setAddresses(addressResponses);

        List<String> familyNics = customer.getFamilyMembers().stream()
                .map(Customer::getNicNumber)
                .sorted()
                .collect(Collectors.toList());
        response.setFamilyMemberNics(familyNics);

        return response;
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
}
