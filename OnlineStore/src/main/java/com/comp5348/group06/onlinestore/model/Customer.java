package com.comp5348.group06.onlinestore.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

/*
Store customer information
 */
@Setter
@Getter
@NoArgsConstructor
@Entity
public class Customer {
    @Id
    @GeneratedValue
    private long customerId;

    @Version
    private int version;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // Storing hashed password

    @Column(nullable = false, unique = true)
    private String emailAddress;

    @Column(nullable = false)
    private long phoneNumber;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    private Collection<Order> orders = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    //constructors
    /*
        public Customer() {
        this.username = "customer";
        this.password = "COMP5348";
        this.emailAddress = "comp5348@example.com";
        this.firstName = "group06";
        this.lastName = "comp5348";
        this.phoneNumber = 534806000;
        this.address = "sample address";
    }
    */

    // Dependency Injection for PasswordEncoder
    private static PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Customer(String username, String password, String emailAddress, long phoneNumber,
                    String firstName, String lastName){
        this.username = username;
        this.password = hashPassword(password);
        this.emailAddress = emailAddress;
        this.phoneNumber = phoneNumber;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Method to hash the password
    private String hashPassword(String password) {
        return passwordEncoder.encode(password); // Hash the password using BCrypt
    }

    //methods
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
