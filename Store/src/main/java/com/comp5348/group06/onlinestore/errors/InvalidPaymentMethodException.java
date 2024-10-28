package com.comp5348.group06.onlinestore.errors;

public class InvalidPaymentMethodException extends RuntimeException {
    public InvalidPaymentMethodException() {
        super("Invalid payment method: Only support credit card");
    }
}
