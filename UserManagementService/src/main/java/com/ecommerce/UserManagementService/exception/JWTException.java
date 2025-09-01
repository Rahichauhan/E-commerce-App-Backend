package com.ecommerce.UserManagementService.exception;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InsufficientAuthenticationException;

public class JWTException extends InsufficientAuthenticationException{
    private HttpStatus status;
    public JWTException(String message,HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
