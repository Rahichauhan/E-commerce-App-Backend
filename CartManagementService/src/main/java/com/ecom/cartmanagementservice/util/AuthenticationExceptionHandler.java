package com.ecom.cartmanagementservice.util;


import com.ecom.cartmanagementservice.exception.JWTException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;


public class AuthenticationExceptionHandler implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        if(authException.getClass().equals(JWTException.class))
        {
            JWTException jwtException = (JWTException) authException;
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Authentication Failed\", \"message\": \"" + jwtException.getMessage() + "\",\"status\": \"" + jwtException.getStatus().name() + "\" ,\"code\": \"" + jwtException.getStatus().value() + "\"}");
        }else{
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Authentication Failed\", \"message\": \"" + authException.getMessage()+"\"}");
        }

    }
}
