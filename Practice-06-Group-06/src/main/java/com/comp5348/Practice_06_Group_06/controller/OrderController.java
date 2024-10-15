package com.comp5348.Practice_06_Group_06.controller;

import com.comp5348.Practice_06_Group_06.dto.OrderDTO;
import com.comp5348.Practice_06_Group_06.errors.InsufficientStockException;
import com.comp5348.Practice_06_Group_06.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/customer/{customerId}/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{storeId}/{itemId}/{itemAmount}")
    public ResponseEntity<?> placeOrder(
            @PathVariable Long customerId,
            @PathVariable Long storeId,
            @PathVariable Long itemId,
            @PathVariable Integer itemAmount
    ){
        String orderStatus = "processing";
        try {
            OrderDTO orderDTO = orderService.placeOrder(customerId, storeId, itemId, orderStatus, itemAmount);
            return ResponseEntity.ok(orderDTO);
        } catch (InsufficientStockException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Insufficient stock");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }


}
