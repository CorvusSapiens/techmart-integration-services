package com.comp5348.group06.onlinestore.errors;

public class InvalidPaymentStatusException extends RuntimeException {
    public InvalidPaymentStatusException() {
        super("Invalid payment status");
    }
}
