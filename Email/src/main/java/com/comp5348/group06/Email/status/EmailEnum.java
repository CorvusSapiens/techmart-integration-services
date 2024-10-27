package com.comp5348.group06.Email.status;

public class EmailEnum {
    public enum EmailStatus {
        PENDING,
        SENT,
        FAILED
    }
    public enum EmailType {
        ORDER_FAILED,
        DELIVERY,
        REFUND;
        public enum DeliveryStatus {
            PICKED_UP,
            SHIPPING,
            DELIVERED,
            LOST
        }

        public enum RefundStatus {
            PENDING,
            COMPLETE,
            FAILED
        }
    }
}