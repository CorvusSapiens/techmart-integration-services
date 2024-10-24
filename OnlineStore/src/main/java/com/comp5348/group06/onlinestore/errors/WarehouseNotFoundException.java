package com.comp5348.group06.onlinestore.errors;

public class WarehouseNotFoundException extends RuntimeException {
    public WarehouseNotFoundException(Long id) {
        super("Could not find warehouse " + id);
    }
}
