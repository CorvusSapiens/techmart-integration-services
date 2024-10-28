package com.comp5348.group06.Delivery.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryResponse {
    private Long deliveryId;
    public Long externalId;
    public String deliveryStatus;
    public DeliveryResponse(Long deliveryId, Long externalId, String deliveryStatus){
        this.deliveryId = deliveryId;
        this.externalId = externalId;
        this.deliveryStatus = deliveryStatus;
    }
}
