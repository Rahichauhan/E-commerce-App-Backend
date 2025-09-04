package com.ecommerce.UserManagementService.exception;

import org.springframework.http.HttpStatus;

public class TokenException extends Exception{
    private HttpStatus status;
    public TokenException(String message,HttpStatus status) {
        super(message);
        this.status = status;
    }
    public HttpStatus getStatus() {
        return status;
    }
}
