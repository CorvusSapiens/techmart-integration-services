package com.comp5348.group06.onlinestore.status;

public class EmailEnum {
    public enum EmailStatus {
        REQUESTED,
        PENDING,
        SENT,
        FAILED
    }
    public enum EmailType {
        ORDER_FAILED;
        private enum DELIVERY {
            PICKED_UP,
            SHIPPING,
            COMPLETE,
        }
        private enum REFUND {
            PENDING,
            COMPLETE,
            FAILED,
        }
    }
}
