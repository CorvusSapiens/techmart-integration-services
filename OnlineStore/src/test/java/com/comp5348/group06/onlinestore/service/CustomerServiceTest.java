package com.comp5348.group06.onlinestore.service;

import com.comp5348.group06.onlinestore.dto.CustomerDTO;
import com.comp5348.group06.onlinestore.errors.CustomerNotFoundException;
import com.comp5348.group06.onlinestore.errors.InvalidPasswordException;
import com.comp5348.group06.onlinestore.errors.InvalidUsernameException;
import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customer = new Customer("username", "$2a$10$hashedPassword", "email@example.com", "1234567890", "First", "Last");
    }

    @Test
    void testNewCustomer_Success() {
        String username = "newUser";
        String password = "password123";

        Customer customer = new Customer(username, "$2a$10$encodedPassword", "new@example.com", "123456789", "New", "User");

        when(customerRepository.findByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("$2a$10$encodedPassword");
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerDTO customerDTO = customerService.newCustomer(username, password, "new@example.com", "123456789", "New", "User");

        assertNotNull(customerDTO);
        assertEquals(username, customerDTO.getUsername());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void testNewCustomer_UsernameAlreadyExists() {
        String username = "existingUser";
        when(customerRepository.findByUsername(username)).thenReturn(Optional.of(customer));

        Exception exception = assertThrows(InvalidUsernameException.class, () -> {
            customerService.newCustomer(username, "password123", "email@example.com", "1234567890", "First", "Last");
        });

        assertEquals("Invalid username", exception.getMessage());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void testGetCustomerById_Success() {
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        CustomerDTO customerDTO = customerService.getCustomerById(customerId);

        assertNotNull(customerDTO);
        assertEquals(customer.getUsername(), customerDTO.getUsername());
    }

    @Test
    void testGetCustomerById_NotFound() {
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(CustomerNotFoundException.class, () -> {
            customerService.getCustomerById(customerId);
        });

        assertEquals("Could not find customer " + customerId, exception.getMessage());
    }

    @Test
    void testUpdateCustomerDetails_Success() {
        Long customerId = 1L;
        String username = "existingUser";
        String password = "password123";
        Customer customer = new Customer(username, "$2a$10$encodedPassword","oldEmail@example.com", "1234567890", "OldFirst", "OldLast");
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(passwordEncoder.encode(password)).thenReturn("$2a$10$encodedPassword");
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        CustomerDTO updatedCustomerDTO = customerService.updateCustomerDetails(customerId, "newEmail@example.com", "9876543210", "NewFirst", "NewLast");

        assertNotNull(updatedCustomerDTO);
        assertEquals("newEmail@example.com", updatedCustomerDTO.getEmailAddress());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void testUpdateCustomerDetails_NotFound() {
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(CustomerNotFoundException.class, () -> {
            customerService.updateCustomerDetails(customerId, "newEmail@example.com", "9876543210", "NewFirst", "NewLast");
        });

        assertEquals("Could not find customer " + customerId, exception.getMessage());
    }

    @Test
    void testUpdatePassword_Success() {
        Long customerId = 1L;
        String newPassword = "newPassword123";
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(passwordEncoder.encode(newPassword)).thenReturn("$2a$10$newEncodedPassword");

        CustomerDTO updatedCustomerDTO = customerService.updatePassword(customerId, newPassword);

        assertNotNull(updatedCustomerDTO);
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void testUpdatePassword_NotFound() {
        Long customerId = 1L;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(CustomerNotFoundException.class, () -> {
            customerService.updatePassword(customerId, "newPassword123");
        });

        assertEquals("Could not find customer " + customerId, exception.getMessage());
    }

    @Test
    void testDeleteCustomer_Success() {
        Long customerId = 1L;
        doNothing().when(customerRepository).deleteById(customerId);

        customerService.deleteCustomer(customerId);

        verify(customerRepository, times(1)).deleteById(customerId);
    }

    @Test
    void testLoginCustomer_Success() {
        String password = "password123";
        when(customerRepository.findByUsername(customer.getUsername())).thenReturn(Optional.of(customer));
        when(passwordEncoder.matches(password, customer.getPassword())).thenReturn(true);

        CustomerDTO customerDTO = customerService.loginCustomer(customer.getUsername(), password);

        assertNotNull(customerDTO);
        assertEquals(customer.getUsername(), customerDTO.getUsername());
        verify(customerRepository, times(1)).findByUsername(customer.getUsername());
    }

    @Test
    void testLoginCustomer_InvalidPassword() {
        String password = "wrongPassword";
        when(customerRepository.findByUsername(customer.getUsername())).thenReturn(Optional.of(customer));
        when(passwordEncoder.matches(password, customer.getPassword())).thenReturn(false);

        Exception exception = assertThrows(InvalidPasswordException.class, () -> {
            customerService.loginCustomer(customer.getUsername(), password);
        });

        assertEquals("Invalid password", exception.getMessage());
        verify(customerRepository, times(1)).findByUsername(customer.getUsername());
    }

    @Test
    void testLoginCustomer_UsernameNotFound() {
        String username = "unknownUser";
        when(customerRepository.findByUsername(username)).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            customerService.loginCustomer(username, "password123");
        });

        assertEquals("username not found: " + username, exception.getMessage());
        verify(customerRepository, times(1)).findByUsername(username);
    }
}
