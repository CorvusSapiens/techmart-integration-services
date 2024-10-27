package com.comp5348.group06.Delivery.service;

import com.comp5348.group06.Delivery.dto.CustomerDTO;
import com.comp5348.group06.Delivery.model.Customer;
import com.comp5348.group06.Delivery.repository.CustomerRepository;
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
    @Transactional
    public CustomerDTO getCustomer(Long customerId){
        Customer customer = customerRepository.getReferenceById(customerId);
        return new CustomerDTO(customer);
    }
}
