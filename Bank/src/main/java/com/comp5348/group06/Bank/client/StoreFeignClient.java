package com.comp5348.group06.Bank.client;

import com.comp5348.group06.Bank.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "OnlineStore", fallback = StoreFeignFallback.class)
@Primary
public interface StoreFeignClient {

    @PostMapping("/api/payment/request")
    public PaymentRequest receivePaymentRequest();

    @PostMapping("/api/payment/{paymentId}/refund")
    public void receiveRefundRequest(@RequestBody RefundRequest request);

}

