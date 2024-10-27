package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.DeliveryController;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Primary
@FeignClient(name = "delivery-service", fallback = DeliveryClientFallback.class)
@RequestMapping("/api/delivery")
public interface DeliveryClient {
    @PostMapping("/request")
    DeliveryController.DeliveryResponse sendDeliveryRequest(@RequestBody DeliveryController.DeliveryRequest deliveryRequest);
}
