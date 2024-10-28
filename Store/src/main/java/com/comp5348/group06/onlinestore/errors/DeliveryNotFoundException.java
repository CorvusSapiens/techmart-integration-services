package com.comp5348.group06.onlinestore.errors;

public class DeliveryNotFoundException extends RuntimeException {
    public DeliveryNotFoundException(Long id) {
        super("Could not find delivery " + id);
    }
}
