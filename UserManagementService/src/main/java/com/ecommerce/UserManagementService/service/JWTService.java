package com.ecommerce.UserManagementService.service;

import com.ecommerce.UserManagementService.exception.JWTException;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
@Service
public class JWTService {
    @Value("${secret.key.name}")
    private String secretkey;

    public JWTService() {
        // Used for generating random keys every time the server is rebooted.
//        try {
//            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
//            SecretKey sk = keyGen.generateKey();
//            secretkey = Base64.getEncoder().encodeToString(sk.getEncoded());
//            System.out.println(secretkey);
//        } catch (NoSuchAlgorithmException e) {
//            throw new RuntimeException(e);
//        }
    }

    public String generateToken(String username,String auth) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("auth",auth);
        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + (60000 * 40)))
                .and()
                .signWith(getKey())
                .compact();

    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretkey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        return extractClaim(token, Claims::getSubject);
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
            throw new JWTException("Token verification failed - Invalid Token",HttpStatus.NOT_ACCEPTABLE);
        }
    }

    public void validateToken(String token, UserDetails userDetails) {
        final String userName = extractUserName(token);
        try {
            Jwts.parser()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token);
            if(!userName.equals(userDetails.getUsername())) throw new JWTException("Token verification failed - User credentials don't match",HttpStatus.CONFLICT);
            if(isTokenExpired(token)) throw new JWTException("Token verification failed - Token Expired", HttpStatus.REQUEST_TIMEOUT);
        } catch (Exception e) {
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
