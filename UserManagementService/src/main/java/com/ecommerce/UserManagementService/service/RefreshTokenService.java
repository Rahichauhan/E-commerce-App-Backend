package com.ecommerce.UserManagementService.service;

import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.exception.TokenException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.model.RefreshToken;
import com.ecommerce.UserManagementService.model.Users;
import com.ecommerce.UserManagementService.repository.RefreshTokenRepository;
import com.ecommerce.UserManagementService.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class RefreshTokenService {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JWTService jwtService;

    public RefreshToken createRefreshToken(String userEmail) throws UserNotFoundException {
        Users user = userRepository.findByEmail(userEmail);
        if(user == null) throw new UserNotFoundException("Unable to find user", HttpStatus.NOT_FOUND);
        RefreshToken refreshToken = RefreshToken.builder().user(user).token(UUID.randomUUID()).expiry(LocalDateTime.now().plusDays(1)).build();
        /* For Testing */ // RefreshToken refreshToken = RefreshToken.builder().user(user).token(UUID.randomUUID()).expiry(LocalDateTime.now().plusMinutes(2)).build();
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken getToken(String email) throws UserNotFoundException {
        Users user = userRepository.findByEmail(email);
        if(user == null) throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        return refreshTokenRepository.findByUser(user);
    }

    public Boolean isExpired(UUID token) throws TokenException {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token);
        if(refreshToken == null) throw new TokenException("Token Not Found",HttpStatus.NOT_FOUND);
        if(refreshToken.getExpiry().isBefore(LocalDateTime.now())){
            return true;
        }else{
            return false;
        }
    }
    public RefreshToken extendExpiry(UUID token) throws TokenException {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token);
        if(refreshToken == null) throw new TokenException("Token Not Found",HttpStatus.NOT_FOUND);
        refreshToken.setExpiry(LocalDateTime.now().plusDays(1));
        /* For Testing */  //refreshToken.setExpiry(LocalDateTime.now().plusMinutes(2));
        refreshToken.setToken(UUID.randomUUID());
        refreshTokenRepository.save(refreshToken);
        return refreshToken;
    }

    public ResponseDTO verifyRefreshToken(String userEmail,UUID token) throws TokenException, UserNotFoundException {
        Users user = userRepository.findByEmail(userEmail);
        if(user == null) throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token);
        if(refreshToken == null) throw new TokenException("Token Not Found",HttpStatus.NOT_FOUND);
        ResponseDTO responseDTO = new ResponseDTO();
        if(user.getEmail().equals(refreshToken.getUser().getEmail())) {
            if (refreshToken.getExpiry().isAfter(LocalDateTime.now())) {
                responseDTO.setMessage("Token Verified Successfully");
                responseDTO.setTimestamp(LocalDateTime.now());
                responseDTO.setStatus(HttpStatus.OK);
                responseDTO.setData(jwtService.generateToken(userEmail, user.getRole().toString()));
                return responseDTO;
            } else {
                responseDTO.setMessage("Token Verification Failed - Please Login Again as Refresh token is expired");
                responseDTO.setTimestamp(LocalDateTime.now());
                responseDTO.setStatus(HttpStatus.BAD_REQUEST);
                return responseDTO;
            }
        }
        else{
            responseDTO.setMessage("Token Verification Failed - User credentials does not match");
            responseDTO.setTimestamp(LocalDateTime.now());
            responseDTO.setStatus(HttpStatus.BAD_REQUEST);
            return responseDTO;
        }
    }

    public void deleteRefreshToken(String userEmail) throws UserNotFoundException {
        Users user = userRepository.findByEmail(userEmail);
        if(user == null) throw new UserNotFoundException("Unable to find user",HttpStatus.NOT_FOUND);
        RefreshToken refreshToken = refreshTokenRepository.findByUser(user);
        refreshTokenRepository.delete(refreshToken);
    }
}
