package com.comp5348.group06.onlinestore.controller;

import com.comp5348.group06.onlinestore.dto.OrderDTO;
import com.comp5348.group06.onlinestore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping ("/customer/{customerId}")
    public ResponseEntity<OrderDTO> placeOrder (@PathVariable Long customerId, @RequestBody PlaceOrderRequest request) {
        OrderDTO orderDTO = orderService.placeOrder(
                customerId,
                request.itemId,
                request.itemAmount,
                request.cardNumber,
                request.shippingAddress
        );
        return new ResponseEntity<>(orderDTO, HttpStatus.CREATED);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderDTO>> findAllByCustomer(@PathVariable Long customerId) {
        List<OrderDTO> orders = orderService.findAllByCustomer(customerId);
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    @GetMapping("/{orderId}/customer/{customerId}")
    public ResponseEntity<OrderDTO> findOneByCustomer(@PathVariable Long orderId,
                                                      @PathVariable Long customerId) {
        OrderDTO orderDTO = orderService.findOneByCustomer(orderId, customerId);
        return new ResponseEntity<>(orderDTO, HttpStatus.OK);
    }

    @PutMapping("/{orderId}/customer/{customerId}")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long customerId,
                                                @PathVariable Long orderId) {
        OrderDTO orderDTO = orderService.cancelOrder(customerId, orderId);
        return new ResponseEntity<>(orderDTO, HttpStatus.OK);
    }

    public static class PlaceOrderRequest {
        public Long itemId;
        public Integer itemAmount;
        public Integer cardNumber;
        public String shippingAddress;
    }

    public static class OrderStatusMessage {
        public Long orderId;
        public String orderStatus;
    }
}
