package com.gl.ChatServer.configuration;
import com.gl.ChatServer.exception.JWTException;
import com.gl.ChatServer.service.JWTService;
import com.gl.ChatServer.util.AuthenticationExceptionHandler;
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
import java.nio.file.AccessDeniedException;
import java.util.Collection;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {
    @Autowired
    private JWTService jwtService;

    @Autowired
    ApplicationContext context;

    @Autowired
    private AuthenticationExceptionHandler authenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException, IOException {
        try{
            String authHeader = request.getHeader("Authorization");
            String token = null;
            String username = null;
            String url = request.getRequestURL().toString().split("/")[3];
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
                username = jwtService.extractUserName(token);
            }else{
                if(!url.equals("web-socket")) throw new JWTException("Token verification failed - No authentication header found",HttpStatus.NOT_FOUND);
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
    }
}
