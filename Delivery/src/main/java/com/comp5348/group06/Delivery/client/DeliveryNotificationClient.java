//package com.comp5348.group06.Delivery.client;
//
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//@FeignClient(name = "store-service", fallback = DeliveryNotificationFallback.class)
//public interface DeliveryNotificationClient {
//
//    @PostMapping("/customer/{customerId}/orders/{orderId}/delivery/notification")
//    String notificationDeliveryToStore(@PathVariable Long customerId, @PathVariable Long orderId, @RequestParam String deliveryStatus);
//
//}
