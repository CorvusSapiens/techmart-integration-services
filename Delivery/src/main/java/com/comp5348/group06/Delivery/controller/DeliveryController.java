package com.comp5348.group06.Delivery.controller;

import com.comp5348.group06.Delivery.dto.DeliveryStatusNotification;
import com.comp5348.group06.Delivery.service.DeliveryService;
import lombok.CustomLog;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping("/customer/{customerId}/order/{orderId}")
    public ResponseEntity<?> updateDeliveryStatusToStore(@PathVariable Long customerId, @PathVariable Long orderId) {
        DeliveryStatusNotification deliveryStatusNotification = deliveryService.updateDeliveryStatus(customerId, orderId);
        return ResponseEntity.ok(Map.of(
                "Customer Id", customerId,
                "Order Id", orderId,
                "Delivery Status", deliveryStatusNotification.getDeliveryStatus(),
                "Delivery Time", deliveryStatusNotification.getTimestamp()
        ));
    }
}
