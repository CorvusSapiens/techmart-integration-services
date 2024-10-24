package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Order;
import com.comp5348.group06.onlinestore.model.WarehouseItem;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ItemDTO {
    private long itemId;
    private String name;
    private String category;
    private String description;
    private String imageUrl;
    private Double price;
    private int totalStock;
    private Collection<Long> orderIds = new ArrayList<>();
    private Collection<Long> warehouseItemIds = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ItemDTO(Item itemEntity) {
        this.itemId = itemEntity.getItemId();
        this.name = itemEntity.getName();
        this.category = itemEntity.getCategory();
        this.description = itemEntity.getDescription();
        this.imageUrl = itemEntity.getImageUrl();
        this.price = itemEntity.getPrice();
        this.totalStock = itemEntity.getTotalStock();
        itemEntity.getOrders().forEach(order ->
                this.orderIds.add(order.getOrderId())
        );
        itemEntity.getWarehouseItems().forEach(warehouseItem ->
                this.warehouseItemIds.add(warehouseItem.getWarehouseItemId())
        );
        this.createdAt = itemEntity.getCreatedAt();
        this.updatedAt = itemEntity.getUpdatedAt();

    }

}
