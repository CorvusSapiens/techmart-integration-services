package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.comp5348.Practice_06_Group_06.model.Warehouse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.aspectj.weaver.ast.Or;

import java.util.ArrayList;
import java.util.Collection;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemDTO {
    private Long id;
    private String name;
    private Double price;
    private Integer amount;
    private Collection<OrderDTO> orders = new ArrayList<>();
    private StoreDTO store;
    private Collection<WarehouseDTO> warehouses = new ArrayList<>();

    public ItemDTO(Item itemEntity){
        this.id = itemEntity.getItemId();
        this.name = itemEntity.getItemName();
        this.price = itemEntity.getItemPrice();
        this.amount = itemEntity.getItemTotalAmount();
        for(Order order: itemEntity.getOrders()){
            this.orders.add(new OrderDTO(order));
        }
        if(itemEntity.getStore() != null){
            this.store = new StoreDTO(itemEntity.getStore());
        }
    }
}
