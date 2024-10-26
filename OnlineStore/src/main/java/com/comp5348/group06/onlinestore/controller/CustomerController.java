package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.dto.CustomerRegistrationDTO;
import com.comp5348.group06.onlinestore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerRegistrationDTO registrationDTO) {
        CustomerDTO createdCustomer = customerService.newCustomer(
                registrationDTO.getUsername(),
                registrationDTO.getPassword(),
                registrationDTO.getEmailAddress(),
                registrationDTO.getPhoneNumber(),
                registrationDTO.getFirstName(),
                registrationDTO.getLastName()
        );
        return ResponseEntity.status(201).body(createdCustomer);
    }

    // get user information
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        CustomerDTO customerDTO = customerService.getCustomerById(id);
        return ResponseEntity.ok(customerDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerDTO customerDTO) {
        customerDTO.setCustomerId(id);
        CustomerDTO updatedCustomer = customerService.updateCustomerDetails(customerDTO);
        return ResponseEntity.ok(updatedCustomer); // HTTP 200 OK
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable Long id, @RequestParam String newPassword) {
        customerService.updatePassword(id, newPassword);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    @PostMapping("/login")
    public ResponseEntity<CustomerDTO> login(@Valid @RequestParam String username, @RequestParam String password) {
        CustomerDTO customerDTO = customerService.loginCustomer(username, password);
        return ResponseEntity.ok(customerDTO);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        String message = "log out successfully";
        return ResponseEntity.ok(message);
    }


}
