package com.comp5348.group06.Delivery.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collection;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryRequest {
    private Long orderId;
    private Collection<SingleDeliveryRequest> requests ;

    public DeliveryRequest(Long orderId, Collection<SingleDeliveryRequest> requests){
        this.orderId = orderId;
        this.requests = requests;
    }
}
