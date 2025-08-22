package com.carddemo.service;

import com.carddemo.dto.CustomerDto;
import com.carddemo.exception.ValidationException;
import com.carddemo.model.Customer;
import com.carddemo.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Customer Service - Customer management operations
 */
@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    private static final int PAGE_SIZE = 10;

    public List<CustomerDto> getAllCustomers(int page) {
        Pageable pageable = PageRequest.of(page, PAGE_SIZE);
        Page<Customer> customerPage = customerRepository.findAll(pageable);
        
        return customerPage.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public CustomerDto getCustomerById(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new ValidationException("Customer ID cannot be empty");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ValidationException("Customer not found"));

        return convertToDto(customer);
    }

    public String createCustomer(CustomerDto customerDto) {
        validateCustomer(customerDto);
        
        Customer customer = convertToEntity(customerDto);
        customer = customerRepository.save(customer);
        return customer.getCustomerId();
    }

    public void updateCustomer(String customerId, CustomerDto customerDto) {
        Customer existing = customerRepository.findById(customerId)
                .orElseThrow(() -> new ValidationException("Customer not found"));
        
        validateCustomer(customerDto);
        
        updateCustomerFields(existing, customerDto);
        customerRepository.save(existing);
    }

    private void validateCustomer(CustomerDto dto) {
        if (dto.getFirstName() == null || dto.getFirstName().trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (dto.getLastName() == null || dto.getLastName().trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (dto.getSsn() != null && !dto.getSsn().matches("\\d{9}")) {
            throw new ValidationException("SSN must be 9 digits");
        }
    }

    private CustomerDto convertToDto(Customer customer) {
        CustomerDto dto = new CustomerDto();
        dto.setCustomerId(customer.getCustomerId());
        dto.setFirstName(customer.getFirstName());
        dto.setMiddleName(customer.getMiddleName());
        dto.setLastName(customer.getLastName());
        dto.setAddressLine1(customer.getAddressLine1());
        dto.setAddressLine2(customer.getAddressLine2());
        dto.setAddressLine3(customer.getAddressLine3());
        dto.setStateCode(customer.getStateCode());
        dto.setCountryCode(customer.getCountryCode());
        dto.setZipCode(customer.getZip());
        dto.setPhoneNumber1(customer.getPhoneNumber1());
        dto.setPhoneNumber2(customer.getPhoneNumber2());
        dto.setSsn(customer.getSsn());
        dto.setGovernmentId(customer.getGovernmentIssuedId());
        dto.setDateOfBirth(customer.getDateOfBirth());
        dto.setEftAccountId(customer.getEftAccountId());
        dto.setPrimaryCardHolder(customer.getPrimaryCardHolderIndicator());
        dto.setFicoScore(customer.getFicoScore());
        return dto;
    }

    private Customer convertToEntity(CustomerDto dto) {
        Customer customer = new Customer();
        updateCustomerFields(customer, dto);
        return customer;
    }

    private void updateCustomerFields(Customer customer, CustomerDto dto) {
        customer.setCustomerId(dto.getCustomerId());
        customer.setFirstName(dto.getFirstName());
        customer.setMiddleName(dto.getMiddleName());
        customer.setLastName(dto.getLastName());
        customer.setAddressLine1(dto.getAddressLine1());
        customer.setAddressLine2(dto.getAddressLine2());
        customer.setAddressLine3(dto.getAddressLine3());
        customer.setStateCode(dto.getStateCode());
        customer.setCountryCode(dto.getCountryCode());
        customer.setZip(dto.getZipCode());
        customer.setPhoneNumber1(dto.getPhoneNumber1());
        customer.setPhoneNumber2(dto.getPhoneNumber2());
        customer.setSsn(dto.getSsn());
        customer.setGovernmentIssuedId(dto.getGovernmentId());
        customer.setDateOfBirth(dto.getDateOfBirth());
        customer.setEftAccountId(dto.getEftAccountId());
        customer.setPrimaryCardHolderIndicator(dto.getPrimaryCardHolder());
        customer.setFicoScore(dto.getFicoScore());
    }
}