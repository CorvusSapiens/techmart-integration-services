package com.comp5348.group06.Delivery.dto;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
public class SingleDeliveryRequest {
    private Long deliveryId;
    private String warehouseName;
    private String itemName;
    private Integer itemAmount;

    public SingleDeliveryRequest(Long deliveryId, String warehouseName, String itemName, Integer itemAmount){
        this.deliveryId = deliveryId;
        this.warehouseName = warehouseName;
        this.itemName = itemName;
        this.itemAmount = itemAmount;
    }

}
