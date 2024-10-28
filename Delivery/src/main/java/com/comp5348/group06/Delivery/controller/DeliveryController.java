package com.comp5348.group06.Delivery.controller;

import com.comp5348.group06.Delivery.dto.DeliveryRequest;
import com.comp5348.group06.Delivery.dto.DeliveryStatusNotification;
import com.comp5348.group06.Delivery.service.DeliveryService;
import lombok.CustomLog;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

//    @PostMapping("/request")
//    public void sendDeliveryRequest(@RequestBody DeliveryRequest deliveryRequest){
//        deliveryService.updateDeliveryStatus(deliveryRequest);
//    };
//
    @PostMapping("/request")
    public void receiveDeliveryRequest(@RequestBody DeliveryRequest deliveryRequest){
        deliveryService.updateDeliveryStatus(deliveryRequest);
    }

}
