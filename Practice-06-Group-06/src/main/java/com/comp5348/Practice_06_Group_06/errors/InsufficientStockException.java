package com.comp5348.Practice_06_Group_06.errors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

//@ResponseStatus(
//        value = HttpStatus.PRECONDITION_FAILED,
//        reason = "Warehouse has insufficient stock to complete the order.")
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
