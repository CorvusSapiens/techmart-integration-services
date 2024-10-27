package com.comp5348.group06.Bank.client;

import com.comp5348.group06.Bank.dto.TransactionRecordDTO;
import com.comp5348.group06.Bank.dto.TransferRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "store-service", fallback = StoreFeignFallback.class)
@Primary
public interface StoreFeignClient {

    @GetMapping("/store/orders/find-by-customerId")
    Long getOrderIdByCustomer(@RequestParam("customerId") Long customerId);

    @PostMapping("/store/orders/{orderId}/update-status")
    String updateOrderStatus(@PathVariable("orderId") Long orderId, @RequestParam String orderStatus, @RequestParam String orderType, @RequestParam String message);

}

