package com.ecom.cartmanagementservice.configuration;


import com.ecom.cartmanagementservice.exception.JWTException;
import com.ecom.cartmanagementservice.service.JWTService;
import com.ecom.cartmanagementservice.util.AuthenticationExceptionHandler;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {
    @Autowired
    private JWTService jwtService;

    @Autowired
    private ApplicationContext context;


    @Autowired
    private AuthenticationExceptionHandler authenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException, IOException {
        try{
            String authHeader = request.getHeader("Authorization");
            String token = null;
            String username = null;
            String url = request.getRequestURL().toString().split("/")[4];
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
                username = jwtService.extractUserName(token);
            }else{
                System.out.println(url);
                if(!url.equals("create-cart")) throw new JWTException("Token verification failed - No authentication header found", HttpStatus.NOT_FOUND);
                else{
                    filterChain.doFilter(request, response);
                    return;
                }
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                if (!token.isEmpty()) {
                    jwtService.validateToken(token,jwtService.extractUserAuthority(token));
                    Collection<? extends GrantedAuthority> authorities = Collections.singleton(new SimpleGrantedAuthority(jwtService.extractUserAuthority(token)));
                    System.out.println("Token Validated");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username,null,authorities);
                    authToken.setDetails(new WebAuthenticationDetailsSource()
                            .buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }else{
                    throw new JWTException("Token verification failed - Token Not found", HttpStatus.NOT_FOUND);
                }
            }
            filterChain.doFilter(request, response);
        }catch (JWTException exception){
            authenticationEntryPoint.commence(request, response, exception);
        }
        catch (JwtException exception){
            authenticationEntryPoint.commence(request, response, new JWTException("Unable to autenticate JWT :"+exception.getMessage(),HttpStatus.BAD_REQUEST));
        }
    }
}
