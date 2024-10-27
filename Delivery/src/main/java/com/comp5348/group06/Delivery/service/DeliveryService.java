package com.comp5348.group06.Delivery.service;

import com.comp5348.group06.Delivery.client.DeliveryNotificationClient;
import com.comp5348.group06.Delivery.config.RabbitMQConfig;
import com.comp5348.group06.Delivery.dto.DeliveryStatusNotification;
import com.comp5348.group06.Delivery.status.DeliveryStatus;
import jakarta.transaction.Transactional;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
public class DeliveryService {
    private final DeliveryNotificationClient deliveryNotificationClient;
    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    @Autowired
    public DeliveryService(DeliveryNotificationClient deliveryNotificationClient, RabbitTemplate rabbitTemplate) {
        this.deliveryNotificationClient = deliveryNotificationClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void notifyStore(Long customerId, Long orderId, DeliveryStatus deliveryStatus) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        DeliveryStatusNotification message = new DeliveryStatusNotification(customerId, orderId, deliveryStatus, timestamp);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.STORE_ROUTING_KEY, message);
    }

    @CircuitBreaker(name = "deliveryService", fallbackMethod = "fallbackNotificationDeliveryToStore")
    public void notificationDeliveryToStore(Long customerId, Long orderId, DeliveryStatus deliveryStatus){
        deliveryNotificationClient.notificationDeliveryToStore(customerId, orderId, deliveryStatus.toString());
        notifyStore(customerId, orderId, deliveryStatus);
    }

    public void fallbackNotificationDeliveryToStore(Long customerId, Long orderId, DeliveryStatus deliveryStatus, Throwable throwable) {
        System.err.println("Fallback: Could not notify store. Order: " + orderId + ", Error: " + throwable.getMessage());
    }

    @Transactional
    public DeliveryStatusNotification updateDeliveryStatus(Long customerId, Long orderId) {
        updateStatusWithDelay(customerId, orderId, DeliveryStatus.RECEIVED, 5000).join();
        notificationDeliveryToStore(customerId, orderId, DeliveryStatus.RECEIVED);

        updateStatusWithDelay(customerId, orderId, DeliveryStatus.PICKED_UP, 5000).join();
        notificationDeliveryToStore(customerId, orderId, DeliveryStatus.PICKED_UP);


        if(!updateStatusWithLoss(customerId, orderId, DeliveryStatus.SHIPPING, 5000).join()) {
            notificationDeliveryToStore(customerId, orderId, DeliveryStatus.SHIPPING);
        }

        if(!updateStatusWithLoss(customerId, orderId, DeliveryStatus.COMPLETE, 5000).join()) {
            notificationDeliveryToStore(customerId, orderId, DeliveryStatus.COMPLETE);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        return new DeliveryStatusNotification(customerId, orderId, DeliveryStatus.COMPLETE, timestamp);
    }

    @Async
    public CompletableFuture<Void> updateStatusWithDelay(Long customerId, Long orderId, DeliveryStatus deliveryStatus, int delay) {
        try {
            Thread.sleep(delay);
            notifyStore(customerId, orderId, deliveryStatus);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(null);
    }

    @Async
    public CompletableFuture<Boolean> updateStatusWithLoss(Long customerId, Long orderId, DeliveryStatus deliveryStatus, int delay) {
        try {
            Thread.sleep(delay);
            if (isPackageLost()) {
                notifyStore(customerId, orderId, DeliveryStatus.LOST);
                return CompletableFuture.completedFuture(false);
            }
            notifyStore(customerId, orderId, deliveryStatus);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return CompletableFuture.completedFuture(true);
    }

    private boolean isPackageLost() {
        return random.nextDouble() < 0.05;
    }
}
