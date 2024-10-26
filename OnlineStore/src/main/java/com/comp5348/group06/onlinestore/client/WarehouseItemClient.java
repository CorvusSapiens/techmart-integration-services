package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.dto.DeliveryDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "warehouse-service", path = "/warehouse", fallback = WarehouseItemClientFallback.class)
public interface WarehouseItemClient {
    @GetMapping("/checkStock/{orderId}/{itemId}")
    Boolean checkStock(@PathVariable("itemId") Long itemId, @PathVariable("orderId") Long orderId);

    @GetMapping("/allocateWarehouse/{orderId}")
    List<DeliveryDTO> allocateWarehouse(@PathVariable("orderId") Long orderId);
}


