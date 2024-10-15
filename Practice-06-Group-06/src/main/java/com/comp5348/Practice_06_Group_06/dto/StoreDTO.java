package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Item;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.comp5348.Practice_06_Group_06.model.Store;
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
public class StoreDTO {
    private Long id;
    private String name;
    private Collection<OrderDTO> orders = new ArrayList<>();
    private Collection<ItemDTO> items = new ArrayList<>();
    private BankDTO account;

    public StoreDTO(Store storeEntity){
        this.id = storeEntity.getStoreId();
        this.name = storeEntity.getStoreName();
        for(Order order: storeEntity.getOrders()) {
            this.orders.add(new OrderDTO(order));
        }
        for(Item item: storeEntity.getItems()){
            this.items.add(new ItemDTO(item));
        }
        if(storeEntity.getAccount() != null){
            this.account = new BankDTO(storeEntity.getAccount());
        }
    }
}
