package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.InvalidPasswordException;
import com.comp5348.group06.onlinestore.errors.InvalidUsernameException;
import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private PasswordEncoder passwordEncoder;

    @Autowired
    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder1){
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder1;
    }

    //methods
    @Transactional
    public CustomerDTO newCustomer(String username, String password, String emailAddress, String phoneNumber,
                                      String firstName, String lastName) {
        if (customerRepository.findByUsername(username).isPresent()) {
            throw new InvalidUsernameException();
        }
        String encodePassword = passwordEncoder.encode(password);
        Customer customer = new Customer(username, encodePassword, emailAddress, phoneNumber, firstName, lastName);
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
    public CustomerDTO updateCustomerDetails(long customerId, String emailAddress, String phoneNumber, String firstName, String lastName) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        customer.setEmailAddress(emailAddress);
        customer.setPhoneNumber(phoneNumber);
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer = customerRepository.save(customer);
        return new CustomerDTO(customer);
    }

    @Transactional
    public CustomerDTO updatePassword(Long customerId, String newPassword) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        customer.setPassword(passwordEncoder.encode(newPassword));
        customerRepository.save(customer);
        return new CustomerDTO(customer);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    @Transactional
    public CustomerDTO loginCustomer(String username, String password) {
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("username not found: " + username));
        if (!passwordEncoder.matches(password, customer.getPassword())) {
            throw new InvalidPasswordException();
        }
        return new CustomerDTO(customer);
    }
}
