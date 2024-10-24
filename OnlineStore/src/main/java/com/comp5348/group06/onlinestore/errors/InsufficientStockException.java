package com.comp5348.group06.onlinestore.errors;

public class InsufficientStockException  extends RuntimeException {
    public InsufficientStockException(Long id) {
        super("Insufficient Item " + id);
    }
}
