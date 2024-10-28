package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;

@RestController
@RequestMapping("/api/deliverys")
public class DeliveryController {
    private final DeliveryService deliveryService;

    @Autowired
    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    public static class SingleDeliveryRequest {
        public Long deliveryId;
        public String warehouseName;
        public String itemName;
        public Integer itemAmount;
    }

    public static class DeliveryRequest {
        public Long orderId;
        public Collection<SingleDeliveryRequest> requests = new ArrayList<>();
    }

    public static class DeliveryResponse {
        public Long deliveryId;
        public Long externalId;
        public String deliveryStatus;
    }

    public static class DeliveryStatusMessage {
        public Long orderId;
        public String deliveryStatus;
    }
}
