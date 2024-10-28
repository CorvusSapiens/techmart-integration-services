package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Warehouse;
import com.comp5348.group06.onlinestore.model.WarehouseItem;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WarehouseItemDTO {
    private long warehouseItemId;
    private long warehouseId;
    private long itemId;
    private int stock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WarehouseItemDTO(WarehouseItem warehouseItemEntity) {
        this.warehouseItemId = warehouseItemEntity.getWarehouseItemId();
        this.warehouseId = warehouseItemEntity.getWarehouse().getWarehouseId();
        this.itemId = warehouseItemEntity.getItem().getItemId();
        this.stock = warehouseItemEntity.getStock();
        this.createdAt = warehouseItemEntity.getCreatedAt();
        this.updatedAt = warehouseItemEntity.getUpdatedAt();
    }
}
