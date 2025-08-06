package com.ecommerce.UserManagementService.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends Exception{
    private HttpStatus status;
    public UserAlreadyExistsException(String message,HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
