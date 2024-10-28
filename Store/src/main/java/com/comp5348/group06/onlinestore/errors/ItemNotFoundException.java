package com.comp5348.group06.onlinestore.errors;

public class ItemNotFoundException  extends RuntimeException {
    public ItemNotFoundException(Long id) {
        super("Could not find item " + id);
    }
}
