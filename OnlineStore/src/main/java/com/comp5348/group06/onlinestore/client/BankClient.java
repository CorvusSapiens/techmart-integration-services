package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.PaymentController;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Primary
@FeignClient(name = "paymentService", fallback = BankClientFallback.class)
@RequestMapping("/api/payment")
public interface BankClient {
    @PostMapping("/request")
    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackSendPaymentRequest")
    PaymentController.PaymentResponse sendPaymentRequest(@RequestBody PaymentController.PaymentRequest request);
}
