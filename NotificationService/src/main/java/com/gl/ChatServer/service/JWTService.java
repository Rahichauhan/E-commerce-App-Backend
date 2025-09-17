package com.gl.ChatServer.service;


import com.gl.ChatServer.dto.ResponseDTO;
import com.gl.ChatServer.exception.JWTException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JWTService {

    @Autowired
    private DiscoveryClient discoveryClient;

    private final RestTemplate restTemplate = new RestTemplate(); // Not load balanced

    @Value("${secret.key.name}")
    private String secretkey;


    public JWTService() {
    }
    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretkey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractUserAuthority(String token) {
        final Claims claims = extractAllClaims(token);
        return claims.get("auth", String.class);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        }catch (ExpiredJwtException e) {
            throw new JWTException("Token verification failed - Token Expired", HttpStatus.REQUEST_TIMEOUT);
        }
        catch (Exception e) {
            System.out.println("Failed at 2" + e.getMessage());
            throw new JWTException("Token verification failed - Invalid Token",HttpStatus.NOT_ACCEPTABLE);
        }
    }

    public void validateToken(String token,String role) {
        final String userName = extractUserName(token);
        ServiceInstance serviceInstance = discoveryClient.getInstances("usermanagementservice").get(0);
        String baseUrl = serviceInstance.getUri().toString();
        String fullUrl = baseUrl + "/verify/"+userName+"/"+role;
        ResponseDTO response = restTemplate.getForObject(fullUrl, ResponseDTO.class);
        if(response.getStatus().isSameCodeAs(HttpStatus.UNAUTHORIZED)) throw new JWTException("Token verification failed - User credentials don't match",HttpStatus.CONFLICT);
        if(isTokenExpired(token)) throw new JWTException("Token verification failed - Token Expired", HttpStatus.REQUEST_TIMEOUT);
        try {
            Jwts.parser()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token);
        } catch (Exception e) {
            System.out.println("Failed at 1" + e.getMessage());
            throw new JWTException("Token verification failed - Invalid Token",HttpStatus.NOT_ACCEPTABLE);
        }

    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
