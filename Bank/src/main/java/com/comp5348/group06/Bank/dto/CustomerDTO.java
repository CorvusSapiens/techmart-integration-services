package com.comp5348.group06.Bank.dto;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.Customer;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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
    private String password;
    private String emailAddress;
    private long phoneNumber;
    private String firstName;
    private String lastName;
    private Collection<Long> accountsId = new ArrayList<>();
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
        customerEntity.getAccounts().forEach(order ->
                this.accountsId.add(order.getAccountId())
        );
        this.createdAt = customerEntity.getCreatedAt();
        this.updatedAt = customerEntity.getUpdatedAt();

    }
}
