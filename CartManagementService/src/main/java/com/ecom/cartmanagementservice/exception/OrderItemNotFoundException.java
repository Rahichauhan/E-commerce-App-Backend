package com.ecom.cartmanagementservice.exception;

import org.springframework.http.HttpStatus;

public class OrderItemNotFoundException extends Exception{
    private HttpStatus status;
    public OrderItemNotFoundException(String message,HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
