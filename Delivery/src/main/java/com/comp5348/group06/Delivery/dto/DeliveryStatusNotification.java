package com.comp5348.group06.Delivery.dto;

import com.comp5348.group06.Delivery.status.DeliveryStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryStatusNotification implements Serializable {
    private Long customerId;
    private Long orderId;
    private DeliveryStatus deliveryStatus;
    private String timestamp;

    public DeliveryStatusNotification(Long customerId, Long orderId, DeliveryStatus deliveryStatus, String timestamp) {
        this.customerId = customerId;
        this.orderId = orderId;
        this.deliveryStatus = deliveryStatus;
        this.timestamp = timestamp;
    }
}
