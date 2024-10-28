package com.comp5348.group06.onlinestore.client;

import com.comp5348.group06.onlinestore.controller.DeliveryController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeliveryClientFallback implements DeliveryClient {
    private static final Logger logger = LoggerFactory.getLogger(DeliveryClientFallback.class);
    @Override
    public DeliveryController.DeliveryResponse sendDeliveryRequest(DeliveryController.DeliveryRequest request) {
        logger.warn("Fallback: Unable to reach delivery service. Request: {}", request);
        DeliveryController.DeliveryResponse fallbackResponse = new DeliveryController.DeliveryResponse();
        fallbackResponse.deliveryStatus ="FAILED";
        return fallbackResponse;
    }
}
