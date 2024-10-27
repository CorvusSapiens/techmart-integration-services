package com.comp5348.group06.Email.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "store-service", fallback = EmailFromStoreFallback.class)
@Primary
public interface EmailFromStoreClient {
    @GetMapping("/customer/{customerId}/order/{orderId}/email/{emailAddress}")
    String storeToCustomerEmail(@PathVariable Long customerId, @PathVariable String emailAddress, @RequestParam String emailType, @RequestParam String emailStatus);

}
