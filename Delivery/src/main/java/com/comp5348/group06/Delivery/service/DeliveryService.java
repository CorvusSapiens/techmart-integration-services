package com.comp5348.group06.Delivery.service;

import com.comp5348.group06.Delivery.dto.DeliveryRequest;
import com.comp5348.group06.Delivery.dto.DeliveryResponse;
import com.comp5348.group06.Delivery.dto.SingleDeliveryRequest;
import com.comp5348.group06.Delivery.model.Order;
import com.comp5348.group06.Delivery.repository.OrderRepository;
import com.comp5348.group06.Delivery.status.DeliveryStatus;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class DeliveryService {
    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    @Autowired
    public DeliveryService(OrderRepository orderRepository, RabbitTemplate rabbitTemplate) {
        this.orderRepository = orderRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void notifyStore(DeliveryResponse deliveryResponse) {
        String routingKey = "deliveryStatus.status.update";
        rabbitTemplate.convertAndSend(routingKey, deliveryResponse);
        System.out.println("Delivery response sent to store: " + deliveryResponse);
    }

    @CircuitBreaker(name = "deliveryCircuitBreaker", fallbackMethod = "fallbackProcessDelivery")
    @Transactional
    public void updateDeliveryStatus(DeliveryRequest deliveryRequest) {
        updateStatus(deliveryRequest, DeliveryStatus.RECEIVED, 5000).join();
        updateStatus(deliveryRequest, DeliveryStatus.PICKED_UP, 5000).join();
        updateStatus(deliveryRequest, DeliveryStatus.SHIPPING, 5000).join();
        updateStatus(deliveryRequest, DeliveryStatus.COMPLETE, 5000).join();
    }

    public void fallbackProcessDelivery(DeliveryRequest deliveryRequest, Throwable throwable) {
        System.err.println("Fallback: Could not notify store. Order: " + deliveryRequest.getOrderId() + ", Error: " + throwable.getMessage());
    }

    private void createAndNotifyOrders(DeliveryRequest deliveryRequest, DeliveryStatus status) {
        Collection<String> warehouseNames = deliveryRequest.getRequests().stream()
                .map(SingleDeliveryRequest::getWarehouseName)
                .collect(Collectors.toList());

        Order order = new Order(warehouseNames, status);
        orderRepository.save(order);

        for (SingleDeliveryRequest request : deliveryRequest.getRequests()) {
            Long deliveryId = request.getDeliveryId();
            Long externalId = order.getOrderId();
            DeliveryResponse deliveryResponse = createDeliveryResponse(deliveryId, externalId, status.toString());
            notifyStore(deliveryResponse);
        }
    }

    @Async
    public CompletableFuture<Boolean> updateStatus(DeliveryRequest deliveryRequest, DeliveryStatus status, int delay) {
        try {
            Thread.sleep(delay);
            if (status == DeliveryStatus.LOST && isPackageLost()) {
                createAndNotifyOrders(deliveryRequest, DeliveryStatus.LOST);
                return CompletableFuture.completedFuture(false);
            } else {
                createAndNotifyOrders(deliveryRequest, status);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(true);
    }

    private boolean isPackageLost() {
        return random.nextDouble() < 0.05;
    }

    private DeliveryResponse createDeliveryResponse(Long deliveryId, Long externalId,
                                                  String deliveryStatus) {
        return new DeliveryResponse(deliveryId, externalId, deliveryStatus);
    }
}
