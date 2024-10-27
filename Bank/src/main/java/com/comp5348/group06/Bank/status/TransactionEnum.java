package com.comp5348.group06.Bank.status;

public class TransactionEnum {
    public enum TransactionStatus {
        REQUESTED,
        PENDING,
        APPROVED,
        REJECTED,
        COMPLETED,
        FAILED,
        ERROR;
    }

    public enum PaymentStatus {
        PENDING,
        COMPLETED,
        SUCCESS,
        FAILED,
        REFUNDED,
        ERROR;
    }

    public enum RefundStatus {
        REQUESTED,
        PENDING,
        APPROVED,
        REJECTED,
        COMPLETED,
        FAILED,
        ERROR;
    }

    public enum PaymentMethods {
        CREDIT_CARD;
    }

    public enum TransactionType {
        PAYMENT,
        REFUND
    }

    public  enum AccountType {
        Customer,
        Store
    }
}
