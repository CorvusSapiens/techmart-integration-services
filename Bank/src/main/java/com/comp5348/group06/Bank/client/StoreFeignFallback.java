package com.comp5348.group06.Bank.client;

import com.comp5348.group06.Bank.dto.TransferRequest;
import org.springframework.stereotype.Component;

@Component
public class StoreFeignFallback implements StoreFeignClient {
    @Override
    public Long getOrderIdByCustomer(Long customerId) {
        return null;
    }

    @Override
    public String updateOrderStatus(Long orderId, String orderStatus, String orderType, String message) {
        return "Fallback: Unable to update order status.";
    }


}
