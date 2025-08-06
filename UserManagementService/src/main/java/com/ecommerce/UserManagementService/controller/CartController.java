package com.ecommerce.UserManagementService.controller;

import com.ecommerce.UserManagementService.clients.CartClient;
import com.ecommerce.UserManagementService.dto.OrderItemDTO;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
public class CartController {

    @Autowired
    private CartClient client;

    @GetMapping("/info")
    public String getinfo(){
        return "Running";
    }


    @PostMapping("/create-cart/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> createCart(@PathVariable UUID uid){
        System.out.println("Inside controller");
        return client.createCart(uid);
    }

    @GetMapping("/get-cart/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> getCart(@PathVariable UUID uid) {
        return client.getCart(uid);
    }

    @PutMapping("/add-item/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> addtoCart(@PathVariable UUID uid, @RequestBody @Valid OrderItemDTO orderItemDTO) {
        return client.addtoCart(uid,orderItemDTO);
    }

    @PutMapping("/remove-item/{uid}/{item}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> removeFromCart(@PathVariable UUID uid,@PathVariable UUID item ){
        return client.removeFromCart(uid,item);
    }

    @PostMapping("/order-items/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> orderItems(@PathVariable UUID uid) {
        return client.orderItems(uid);
    }

}
