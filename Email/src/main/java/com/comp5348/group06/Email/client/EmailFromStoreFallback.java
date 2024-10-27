package com.comp5348.group06.Email.client;

import org.springframework.stereotype.Component;

@Component
public class EmailFromStoreFallback implements EmailFromStoreClient{
    @Override
    public String storeToCustomerEmail(Long customerId, String emailAddress, String emailType, String emailStatus) {
        return "Fallback: Unable to update order status.";
    }

}
