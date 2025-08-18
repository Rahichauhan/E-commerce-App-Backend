package com.ecom.cartmanagementservice.controller;

import com.ecom.cartmanagementservice.dto.OrderItemDTO;
import com.ecom.cartmanagementservice.dto.ResponseDTO;
import com.ecom.cartmanagementservice.exception.CartAlreadyExistsException;
import com.ecom.cartmanagementservice.exception.CartNotFoundException;
import com.ecom.cartmanagementservice.exception.OrderItemNotFoundException;
import com.ecom.cartmanagementservice.service.CartManagementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartManagementService service;

    @GetMapping("/get-info")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ResponseDTO> getInfo(){
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setMessage("Cart Server is running");
        responseDTO.setStatus(HttpStatus.OK);
        responseDTO.setTimestamp(LocalDateTime.now());
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PostMapping("/create-cart/{uid}")
    public ResponseEntity<ResponseDTO> createCart(@PathVariable UUID uid) throws CartAlreadyExistsException {
        ResponseDTO responseDTO = service.createCart(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @GetMapping("/get-cart/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> getCart(@PathVariable UUID uid) throws CartNotFoundException {
        ResponseDTO responseDTO = service.getCart(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/empty-cart/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> emptyCart(@PathVariable UUID uid) throws CartNotFoundException {
        ResponseDTO responseDTO = service.emptyCart(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/add-item/{uid}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> addtoCart(@PathVariable UUID uid, @RequestBody @Valid OrderItemDTO orderItemDTO) throws CartNotFoundException {
        ResponseDTO responseDTO = service.addItemToCart(uid,orderItemDTO);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/remove-item/{uid}/{item}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> removeFromCart(@PathVariable UUID uid,@PathVariable UUID item) throws CartNotFoundException, OrderItemNotFoundException {
        ResponseDTO responseDTO = service.removeItemFromCart(uid,item);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/update-item/{uid}/{item}/{count}")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> updateCartItem(@PathVariable UUID uid,@PathVariable UUID item,@PathVariable int count) throws Exception {
        ResponseDTO responseDTO = service.updateItemCount(uid,item,count);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }
}
