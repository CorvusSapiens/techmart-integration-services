package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.InvalidPasswordException;
import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final static BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    //methods
    @Transactional
    public CustomerDTO newCustomer(String username, String password, String emailAddress, long phoneNumber,
                                      String firstName, String lastName) {
        Customer customer = new Customer(username, password, emailAddress, phoneNumber, firstName, lastName);
        customer = customerRepository.save(customer);
        return new CustomerDTO(customer);
    }

    @Transactional
    public CustomerDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return new CustomerDTO(customer);
    }

    @Transactional
    public CustomerDTO updateCustomerDetails(CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(customerDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(customerDTO.getCustomerId()));
        customer.setEmailAddress(customerDTO.getEmailAddress());
        customer.setPhoneNumber(customerDTO.getPhoneNumber());
        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer = customerRepository.save(customer);
        return new CustomerDTO(customer);
    }

    @Transactional
    public void updatePassword(Long customerId, String newPassword) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        customer.setPassword(passwordEncoder.encode(newPassword));
        customerRepository.save(customer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    @Transactional
    public CustomerDTO loginCustomer(String username, String password) {
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("username not found: " + username));
        if (passwordEncoder.matches(password, customer.getPassword())) {
            return new CustomerDTO(customer);
        }else {
            throw new InvalidPasswordException();
        }
    }
}
