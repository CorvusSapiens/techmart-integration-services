package com.comp5348.group06.Bank.client;

import com.comp5348.group06.Bank.dto.PaymentRequest;
import com.comp5348.group06.Bank.dto.RefundRequest;
import com.comp5348.group06.Bank.dto.TransferRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@Component
public class StoreFeignFallback implements StoreFeignClient {
    @Override
    public PaymentRequest receivePaymentRequest(){
        Long paymentId = null;
        BigDecimal amount = null;
        PaymentRequest paymentRequest = new PaymentRequest(paymentId, amount);
        return paymentRequest;
    }

    @Override
    public void receiveRefundRequest(@RequestBody RefundRequest request){
    }


}
