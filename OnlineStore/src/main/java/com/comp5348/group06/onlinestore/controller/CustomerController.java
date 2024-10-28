package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerDTO> register(@Valid @RequestBody RegisterRequest request) {
        CustomerDTO newCustomer = customerService.newCustomer(
                request.username,
                request.password,
                request.emailAddress,
                request.phoneNumber,
                request.firstName,
                request.lastName
        );
        return ResponseEntity.status(201).body(newCustomer);
    }

    // get user information
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomerById(@PathVariable Long id) {
        CustomerDTO customerDTO = customerService.getCustomerById(id);
        return ResponseEntity.ok(customerDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest request) {
        CustomerDTO customer = customerService.updateCustomerDetails(
                id,
                request.emailAddress,
                request.phoneNumber,
                request.firstName,
                request.lastName
        );
        return ResponseEntity.ok(customer);
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<CustomerDTO> updatePassword(@PathVariable Long id, @RequestBody UpdatePasswordRequest request) {
        CustomerDTO customer = customerService.updatePassword(id, request.password);
        return ResponseEntity.ok(customer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }

    @PostMapping("/login")
    public ResponseEntity<CustomerDTO> login(@Valid @RequestBody LoginRequest request) {
        CustomerDTO customerDTO = customerService.loginCustomer(request.username, request.password);
        return ResponseEntity.ok(customerDTO);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        String message = "log out successfully";
        return ResponseEntity.ok(message);
    }

    public static class RegisterRequest {
        public String username;
        public String password;
        public String emailAddress;
        public String phoneNumber;
        public String firstName;
        public String lastName;
    }

    public static class UpdateCustomerRequest {
        public String emailAddress;
        public String phoneNumber;
        public String firstName;
        public String lastName;
    }

    public static class UpdatePasswordRequest {
        public String password;
    }

    public static class LoginRequest {
        public String username;
        public String password;
    }

}
