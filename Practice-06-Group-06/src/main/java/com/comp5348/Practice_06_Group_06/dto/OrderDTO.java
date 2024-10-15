package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Customer;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDTO {
    private Long id;
    private String status;
    private LocalDateTime time;
    private Integer itemAmount;
    private CustomerDTO customer;
    private StoreDTO store;
    private ItemDTO item;
    private DeliveryDTO delivery;

    public OrderDTO(Order orderEntity){
        this.id = orderEntity.getOrderId();
        this.status = orderEntity.getOrderStatus();
        this.time = orderEntity.getOrderTime();
        this.itemAmount = orderEntity.getItemAmount();

        if(orderEntity.getCustomer() != null) {
            this.customer = new CustomerDTO(orderEntity.getCustomer());
        }
        if(orderEntity.getStore() != null) {
            this.store = new StoreDTO(orderEntity.getStore());
        }
        if(orderEntity.getItem() != null) {
            this.item = new ItemDTO(orderEntity.getItem());
        }
        if(orderEntity.getDelivery() != null) {
            this.delivery = new DeliveryDTO(orderEntity.getDelivery());
        }
    }
}
