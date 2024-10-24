package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Delivery;
import com.comp5348.group06.onlinestore.model.Warehouse;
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
public class WarehouseDTO {
    private long warehouseId;
    private String warehouseName;
    private String location;
    private String address;
    private String contactNumber;
    private String emailAddress;
    private Integer totalCapacity;
    private Integer availableCapacity; // auto-calculated
    private Collection<Long> warehouseItemIds = new ArrayList<>();
    private Collection<Long> deliveryIds = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WarehouseDTO(Warehouse warehouseEntity) {
        this.warehouseId = warehouseEntity.getWarehouseId();
        this.warehouseName = warehouseEntity.getWarehouseName();
        this.location = warehouseEntity.getLocation();
        this.address = warehouseEntity.getAddress();
        this.contactNumber = warehouseEntity.getContactNumber();
        this.emailAddress = warehouseEntity.getEmailAddress();
        this.totalCapacity = warehouseEntity.getTotalCapacity();
        this.availableCapacity = warehouseEntity.getAvailableCapacity();
        warehouseEntity.getWarehouseItems().forEach(item ->
                this.warehouseItemIds.add(item.getWarehouseItemId())
        );
        warehouseEntity.getDeliveries().forEach(delivery ->
                this.deliveryIds.add(delivery.getDeliveryId())
        );
        this.createdAt = warehouseEntity.getCreatedAt();
        this.updatedAt = warehouseEntity.getUpdatedAt();
    }
}
