package com.ecom.cartmanagementservice.exception;

import org.springframework.http.HttpStatus;

public class CartAlreadyExistsException extends Exception{
    private HttpStatus status;
    public CartAlreadyExistsException(String message,HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
