package com.comp5348.Practice_06_Group_06.controller;

import com.comp5348.Practice_06_Group_06.service.BankService;
import com.comp5348.Practice_06_Group_06.service.OrderService;
import com.comp5348.Practice_06_Group_06.service.StoreService;
import com.comp5348.Practice_06_Group_06.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customer/{customerId}")
public class StoreController {
    private StoreService storeService;
    private OrderService orderService;
    private WarehouseService warehouseService;
    private BankService bankService;

    @Autowired
    public StoreController(StoreService storeService, OrderService orderService, WarehouseService warehouseService, BankService bankService) {

        this.storeService = storeService;
        this.orderService = orderService;
        this.warehouseService = warehouseService;
        this.bankService = bankService;
    }

    @PostMapping("/allocate/{orderId}")
    public ResponseEntity<?> allocateOrder(@PathVariable Long orderId){
        try {
            warehouseService.allocateWarehouse(orderId);
            return ResponseEntity.ok("Order allocated successfully.");
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Order allocation failed");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    // not complete
    @PostMapping("/sendDeliveryRequest/{orderId}")
    public ResponseEntity<?> sendDeliveryRequest(@PathVariable Long orderId){
        try{
            bankService.transferPayment();
        } catch (RuntimeException e){

        }
    }
}
