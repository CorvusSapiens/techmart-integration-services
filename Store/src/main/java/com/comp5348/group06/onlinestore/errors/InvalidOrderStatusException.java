package com.comp5348.group06.onlinestore.errors;

public class InvalidOrderStatusException extends RuntimeException {
    public InvalidOrderStatusException() {
        super("invalid order status");
    }
}
