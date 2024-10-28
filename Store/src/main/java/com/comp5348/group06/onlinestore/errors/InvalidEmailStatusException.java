package com.comp5348.group06.onlinestore.errors;

public class InvalidEmailStatusException extends RuntimeException {
    public InvalidEmailStatusException() {
        super("Invalid email status");
    }
}
