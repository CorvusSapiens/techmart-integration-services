package com.comp5348.group06.onlinestore.errors;

public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(Long id) {
        super("Could not find payment " + id);
    }
}
