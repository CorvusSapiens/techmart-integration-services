package com.comp5348.group06.Bank.service;

import com.comp5348.group06.Bank.dto.CustomerDTO;
import com.comp5348.group06.Bank.model.Customer;
import com.comp5348.group06.Bank.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

//    @Transactional
//    public CustomerDTO createCustomer(String firstName, String lastName) {
//        Customer customer = new Customer(firstName, lastName);
//        customer = customerRepository.save(customer);
//        return new CustomerDTO(customer);
//    }

    // Code for completing savings goals
    @Transactional
    public CustomerDTO getCustomer(Long customerId) {
        Customer customer = customerRepository.getReferenceById(customerId);
        return new CustomerDTO(customer);
    }
}