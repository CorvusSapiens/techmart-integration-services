package com.comp5348.group06.onlinestore.errors;

public class WarehouseItemNotFoundException extends RuntimeException {
    public WarehouseItemNotFoundException(Long id) {
        super("Could not find warehouse item " + id);
    }
}
