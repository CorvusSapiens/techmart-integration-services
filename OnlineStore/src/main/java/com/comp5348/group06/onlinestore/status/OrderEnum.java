package com.comp5348.group06.onlinestore.status;

public class OrderEnum {
    public enum OrderStatus {
        WAITINGPAYMENT,
        PENDING,
        SHIPPING,
        DELIVERED,
        CANCELLED,
        FAILED;
    }
}
