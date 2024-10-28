package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Customer;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDTO {
    private long customerId;
    private String username;
    @Email
    private String emailAddress;
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private Collection<Long> orderIds = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CustomerDTO(Customer customerEntity){
        if(customerEntity != null) {
            this.customerId = customerEntity.getCustomerId();
            this.username = customerEntity.getUsername();
            this.emailAddress = customerEntity.getEmailAddress();
            this.phoneNumber = customerEntity.getPhoneNumber();
            this.firstName = customerEntity.getFirstName();
            this.lastName = customerEntity.getLastName();
            customerEntity.getCustomerOrders().forEach(order ->
                    this.orderIds.add(order.getOrderId())
            );
            this.createdAt = customerEntity.getCreatedAt();
            this.updatedAt = customerEntity.getUpdatedAt();
        } else {
            throw new IllegalArgumentException("Customer entity cannot be null");
        }

    }
}
