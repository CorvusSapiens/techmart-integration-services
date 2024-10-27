package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.PaymentController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class BankClientFallback implements BankClient {
    private static final Logger logger = LoggerFactory.getLogger(BankClientFallback.class);
    @Override
    public void sendPaymentRequest(PaymentController.PaymentRequest request) {
        logger.warn("Fallback: Unable to reach bank service. Request: {}", request);
    }
    @Override
    public void sendRefundRequest(PaymentController.RefundRequest request) {
        logger.warn("Fallback: Unable to process refund request. Request: {}", request);;
    }
}

