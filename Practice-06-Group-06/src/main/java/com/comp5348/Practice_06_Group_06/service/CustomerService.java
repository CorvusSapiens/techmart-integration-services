package com.comp5348.Practice_06_Group_06.service;

import com.comp5348.Practice_06_Group_06.dto.CustomerDTO;
import com.comp5348.Practice_06_Group_06.model.Customer;
import com.comp5348.Practice_06_Group_06.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerDTO createCustomer(String username, String password) {
        Customer customer = new Customer(username, password);
        customer = customerRepository.save(customer);
        return new CustomerDTO(customer);
    }
}
