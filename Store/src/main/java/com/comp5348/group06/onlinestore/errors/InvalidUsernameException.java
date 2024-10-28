package com.comp5348.group06.onlinestore.errors;

public class InvalidUsernameException extends RuntimeException {
    public InvalidUsernameException() {
        super("Invalid username");
    }
}
