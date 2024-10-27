package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.PaymentController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class BankRefundClientFallback implements BankRefundClient {
    private static final Logger logger = LoggerFactory.getLogger(BankRefundClientFallback.class);
    @Override
    public PaymentController.RefundResponse sendRefundRequest(PaymentController.RefundRequest request) {
        logger.warn("Fallback: Unable to process refund request. Request: {}", request);
        PaymentController.RefundResponse fallbackResponse = new PaymentController.RefundResponse();
        fallbackResponse.refundStatus = "FAILED";
        return fallbackResponse;
    }
}

