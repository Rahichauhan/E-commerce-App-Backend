package com.ecom.cartmanagementservice.controller;

import com.ecom.cartmanagementservice.dto.OrderItemDTO;
import com.ecom.cartmanagementservice.dto.ResponseDTO;
import com.ecom.cartmanagementservice.exception.CartAlreadyExistsException;
import com.ecom.cartmanagementservice.exception.CartNotFoundException;
import com.ecom.cartmanagementservice.exception.OrderItemNotFoundException;
import com.ecom.cartmanagementservice.service.CartManagementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartManagementService service;

    @PostMapping("/create-cart/{uid}")
    public ResponseEntity<ResponseDTO> createCart(@PathVariable UUID uid) throws CartAlreadyExistsException {
        ResponseDTO responseDTO = service.createCart(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @GetMapping("/get-cart/{uid}")
    public ResponseEntity<ResponseDTO> getCart(@PathVariable UUID uid) throws CartNotFoundException {
        ResponseDTO responseDTO = service.getCart(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/add-item/{uid}")
    public ResponseEntity<ResponseDTO> addtoCart(@PathVariable UUID uid, @RequestBody @Valid OrderItemDTO orderItemDTO) throws CartNotFoundException {
        ResponseDTO responseDTO = service.addItemToCart(uid,orderItemDTO);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/remove-item/{uid}/{item}")
    public ResponseEntity<ResponseDTO> removeFromCart(@PathVariable UUID uid,@PathVariable UUID item) throws CartNotFoundException, OrderItemNotFoundException {
        ResponseDTO responseDTO = service.removeItemFromCart(uid,item);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PostMapping("/order-items/{uid}")
    public ResponseEntity<ResponseDTO> orderItems(@PathVariable UUID uid) throws CartNotFoundException {
        ResponseDTO responseDTO = service.orderItems(uid);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }

    @PutMapping("/update-item/{uid}/{item}/{count}")
    public ResponseEntity<ResponseDTO> updateCartItem(@PathVariable UUID uid,@PathVariable UUID item,@PathVariable int count) throws Exception {
        ResponseDTO responseDTO = service.updateItemCount(uid,item,count);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }
}
