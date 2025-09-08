package com.ecommerce.UserManagementService.clients;

import com.ecommerce.UserManagementService.dto.ResponseDTO;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "cart",url = "http://localhost:8081",path="/cart")
public interface CartClient {

    @PostMapping("/create-cart/{uid}")
    public ResponseEntity<ResponseDTO> createCart(@PathVariable UUID uid);

}
