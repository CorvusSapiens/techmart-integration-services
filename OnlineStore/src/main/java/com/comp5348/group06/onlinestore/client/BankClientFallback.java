package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.PaymentController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class BankClientFallback implements BankClient {
    private static final Logger logger = LoggerFactory.getLogger(BankClientFallback.class);
    @Override
    public PaymentController.PaymentResponse sendPaymentRequest(PaymentController.PaymentRequest request) {
        logger.warn("Fallback: Unable to reach bank service. Request: {}", request);
        PaymentController.PaymentResponse fallbackResponse = new PaymentController.PaymentResponse();
        fallbackResponse.paymentStatus = "FAILED";
        fallbackResponse.failureReason = "Bank payment service is unavailable";
        return fallbackResponse;
    }
}

