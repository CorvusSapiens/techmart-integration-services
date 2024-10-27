package com.comp5348.group06.Delivery.service;

import com.comp5348.group06.Delivery.dto.OrderDTO;
import com.comp5348.group06.Delivery.model.Order;
import com.comp5348.group06.Delivery.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    @Transactional
    public OrderDTO getOrder(Long orderId){
        Order order = orderRepository.getReferenceById(orderId);
        return new OrderDTO(order);
    }
}
