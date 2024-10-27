package com.comp5348.group06.onlinestore.status;

public class EmailEnum {
    public enum EmailStatus {
        REQUESTED,
        PENDING,
        SENT,
        FAILED
    }
    public enum EmailType {
        ORDER_FAILED,
        DELIVERY_STATUS,
        REFUND_STATUS,
    }
}
