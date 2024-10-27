package com.comp5348.group06.Delivery.dto;

import com.comp5348.group06.Delivery.model.Order;
import com.comp5348.group06.Delivery.status.DeliveryStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDTO {
    private Long orderId;
    private Long customerId;
    private String shippingAddress;
    private DeliveryStatus orderStatus;
    private String cancellationReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public OrderDTO(Order orderEntity) {
        this.orderId = orderEntity.getOrderId();
        this.customerId = orderEntity.getCustomer().getCustomerId();
        this.shippingAddress = orderEntity.getShippingAddress();
        this.orderStatus = orderEntity.getDeliveryStatus();
        this.createdAt = orderEntity.getCreatedAt();
        this.updatedAt = orderEntity.getUpdatedAt();
    }

}
