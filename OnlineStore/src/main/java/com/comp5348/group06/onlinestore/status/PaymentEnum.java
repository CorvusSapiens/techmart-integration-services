package com.comp5348.group06.onlinestore.status;

public class PaymentEnum {

    public enum PaymentMethods {
        CREDIT_CARD;
    }
    public enum PaymentStatus {
        REQUESTED,
        PENDING,
        COMPLETED,
        FAILED,
        REFUNDED,
    }

    public enum RefundStatus {
        REQUESTED,
        PENDING,
        APPROVED,
        REJECTED,
        COMPLETE,
        FAILED;
    }


}
