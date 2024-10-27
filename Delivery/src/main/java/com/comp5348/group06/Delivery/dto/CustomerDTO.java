package com.comp5348.group06.Delivery.dto;

import com.comp5348.group06.Delivery.model.Customer;
import com.comp5348.group06.Delivery.model.Order;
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
    private String firstName;
    private String lastName;
    private Collection<OrderDTO> orders = new ArrayList<>();

    public CustomerDTO(Customer customerEntity) {
        this.id = customerEntity.getCustomerId();
        this.firstName = customerEntity.getFirstName();
        this.lastName = customerEntity.getLastName();
//        for (Order order : customerEntity.getOrders()) {
//            this.orders.add(new OrderDTO(order));
//        }
    }
}
