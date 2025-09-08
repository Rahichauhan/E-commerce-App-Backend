package com.ecommerce.UserManagementService.configuration;

import com.ecommerce.UserManagementService.exception.JWTException;
import com.ecommerce.UserManagementService.service.EComUserDetailService;
import com.ecommerce.UserManagementService.service.JWTService;
import com.ecommerce.UserManagementService.util.AuthenticationExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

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
            String url = request.getRequestURL().toString().split("/")[3];
            boolean required = url.equals("register-user") || url.equals("register-admin") || url.equals("login-admin") || url.equals("login-user") || url.equals("verify") || url.equals("access");
            if (authHeader != null && authHeader.startsWith("Bearer ") ) {
                token = authHeader.substring(7);
                if(token.isEmpty()) throw new JWTException("Token verification failed - Token Not found", HttpStatus.NOT_FOUND);
                username = jwtService.extractUserName(token);
            }
            else{
                if(!required) throw new JWTException("Token verification failed - No authentication header found",HttpStatus.NOT_FOUND);
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = context.getBean(EComUserDetailService.class).loadUserByUsername(username);
                jwtService.validateToken(token, userDetails);
                    System.out.println("Token Validated");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource()
                            .buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

            }
            filterChain.doFilter(request, response);
        } catch (JWTException exception){
            authenticationEntryPoint.commence(request, response, exception);
        }
    }
}
