package com.ecommerce.UserManagementService.controller;

import com.ecommerce.UserManagementService.dto.ResponseDTO;
import com.ecommerce.UserManagementService.dto.TokenVerificationDTO;
import com.ecommerce.UserManagementService.exception.TokenException;
import com.ecommerce.UserManagementService.exception.UserNotFoundException;
import com.ecommerce.UserManagementService.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class RefreshTokenController {
    @Autowired
    private RefreshTokenService refreshTokenService;

    @PostMapping("/access/verify-token")
    public ResponseEntity<ResponseDTO> verifyToken(@RequestBody TokenVerificationDTO tokenVerificationDTO) throws UserNotFoundException, TokenException {
        ResponseDTO responseDTO = refreshTokenService.verifyRefreshToken(tokenVerificationDTO.getEmail(),tokenVerificationDTO.getToken());
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

}
