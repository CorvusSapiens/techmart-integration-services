package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Customer;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerDTO {
    private Long id;
    private String username;
    private Collection<OrderDTO> orders = new ArrayList<>();
    private BankDTO account;

    public CustomerDTO(Customer customerEntity){
        this.id = customerEntity.getCustomerId();
        this.username= customerEntity.getUsername();
        for(Order order: customerEntity.getOrders()) {
            this.orders.add(new OrderDTO(order));
        }
        if (customerEntity.getAccount() != null) {
            this.account = new BankDTO(customerEntity.getAccount());
        }
    }
}
