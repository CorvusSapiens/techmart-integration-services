package com.comp5348.group06.onlinestore.errors;

public class InvalidDeliveryStatusException extends RuntimeException {
    public InvalidDeliveryStatusException() {
        super("Invalid delivery status");
    }
}
