package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Delivery;
import com.comp5348.group06.onlinestore.status.DeliveryEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryDTO {
    private long deliveryId;
    private long externalDeliveryId;
    private DeliveryEnum.DeliveryStatus deliveryStatus;
    private long orderId;
    private long warehouseId;
    private int deliveryAmount;
    private String deliveryAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime endAt;

    public DeliveryDTO(Delivery deliveryEntity) {
        this.deliveryId = deliveryEntity.getDeliveryId();
        this.externalDeliveryId = deliveryEntity.getExternalDeliveryId();
        this.deliveryStatus = deliveryEntity.getDeliveryStatus();
        this.orderId = deliveryEntity.getOrder().getOrderId();
        this.warehouseId = deliveryEntity.getWarehouse().getWarehouseId();
        this.deliveryAmount = deliveryEntity.getDeliveryAmount();
        this.deliveryAddress = deliveryEntity.getDeliveryAddress();
        this.createdAt = deliveryEntity.getCreatedAt();
        this.updatedAt = deliveryEntity.getUpdatedAt();
        this.endAt = deliveryEntity.getEndAt();
    }

}
