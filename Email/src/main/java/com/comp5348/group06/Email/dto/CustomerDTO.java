package com.comp5348.group06.Email.dto;

import com.comp5348.group06.Email.model.Customer;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDTO {
    private Long customerId;
    private String username;
    private String password;
    private String emailAddress;
    private Long phoneNumber;
    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CustomerDTO(Customer customerEntity){
        this.customerId = customerEntity.getCustomerId();
        this.username= customerEntity.getUsername();
        this.password = customerEntity.getPassword();
        this.emailAddress = customerEntity.getEmailAddress();
        this.phoneNumber = customerEntity.getPhoneNumber();
        this.firstName = customerEntity.getFirstName();
        this.lastName = customerEntity.getLastName();
        this.createdAt = customerEntity.getCreatedAt();
        this.updatedAt = customerEntity.getUpdatedAt();

    }
}
