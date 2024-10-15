package com.comp5348.Practice_06_Group_06.dto;

import com.comp5348.Practice_06_Group_06.model.Delivery;
import com.comp5348.Practice_06_Group_06.model.Order;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@RequiredArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeliveryDTO {
    private Long id;
    private String status;
    private LocalDate time;
    private OrderDTO order;

    public DeliveryDTO(Delivery deliveryEntity){
        this.id = deliveryEntity.getDeliveryId();
        this.status = deliveryEntity.getDeliveryStatus();
        this.time = deliveryEntity.getDeliveryDate();
        if (deliveryEntity.getOrder() != null){
            this.order = new OrderDTO(deliveryEntity.getOrder());
        }
    }
}
