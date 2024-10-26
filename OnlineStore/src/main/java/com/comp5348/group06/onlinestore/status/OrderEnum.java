package com.comp5348.group06.onlinestore.status;

public class OrderEnum {
    public enum OrderStatus {
        WAITING_CHECKING,
        STOCK_CHECKED,
        WAITING_PAYMENT,
        PAYMENT_COMPLETE,
        WAITING_DELIVERY,
        SHIPPING,
        COMPLETE,
        CANCELLED,
        FAILED;
    }
}
