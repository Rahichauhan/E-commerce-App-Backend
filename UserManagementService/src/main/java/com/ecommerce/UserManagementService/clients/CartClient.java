package com.ecommerce.UserManagementService.clients;

import com.ecommerce.UserManagementService.dto.OrderItemDTO;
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

    @GetMapping("/get-cart/{uid}")
    public ResponseEntity<ResponseDTO> getCart(@PathVariable UUID uid);

    @PutMapping("/add-item/{uid}")
    public ResponseEntity<ResponseDTO> addtoCart(@PathVariable UUID uid, @RequestBody @Valid OrderItemDTO orderItemDTO);

    @PutMapping("/remove-item/{uid}/{item}")
    public ResponseEntity<ResponseDTO> removeFromCart(@PathVariable UUID uid,@PathVariable UUID item );

    @PostMapping("/order-items/{uid}")
    public ResponseEntity<ResponseDTO> orderItems(@PathVariable UUID uid);

    @PutMapping("/update-item/{uid}/{item}/{count}")
    public ResponseEntity<ResponseDTO> updateCartItem(@PathVariable UUID uid,@PathVariable UUID item,@PathVariable int count);

}
