package com.comp5348.group06.onlinestore.mock;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class BankMock {
    private final RabbitTemplate rabbitTemplate;
    private final Map<String, String> paymentStatusMap = new HashMap<>();
    private final Random random = new Random();

    public BankMock(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Mock processing of payment requests
    public ResponseEntity<Map<String, String>> processPayment(String orderId, double amount, String paymentMethod) {
        // "Record the initial status as 'pending'"
        paymentStatusMap.put(orderId, "PENDING");
        Map<String, String> response = new HashMap<>();
        response.put("status", "PENDING");
        response.put("message", "Payment is processing for CustomerOrder ID: " + orderId);

        // Mock processing of asynchronous payments
        CompletableFuture.runAsync(() -> simulatePaymentUpdate(orderId, amount));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Mock updating of payment status
    @Async
    public void simulatePaymentUpdate(String orderId, double amount) {
        try {
            // Mock payment processing time
            Thread.sleep(3000);

            // Randomly generate payment status (success or failure)
            String status;
            if (random.nextInt(10) < 7) { // 70%
                status = "SUCCESS";
            } else { // 30%
                status = "FAILURE";
            }

            // Update payment status
            paymentStatusMap.put(orderId, status);

            // Prepare to update payment status
            Map<String, String> paymentStatusUpdate = new HashMap<>();
            paymentStatusUpdate.put("orderId", orderId);
            paymentStatusUpdate.put("status", status);

            // Send messages to the Store based on payment status
            sendPaymentStatusUpdate(paymentStatusUpdate);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Send payment status update messages to the message queue
    private void sendPaymentStatusUpdate(Map<String, String> paymentStatusUpdate) {
        String exchange = "paymentExchange"; // Exchange name
        String routingKey = "payment.status.update"; // Routing key

        // Send payment status updates to RabbitMQ
        rabbitTemplate.convertAndSend(exchange, routingKey, paymentStatusUpdate);
    }
}
