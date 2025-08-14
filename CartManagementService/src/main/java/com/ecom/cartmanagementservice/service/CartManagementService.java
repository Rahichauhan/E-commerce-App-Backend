package com.ecom.cartmanagementservice.service;

import com.ecom.cartmanagementservice.dto.OrderItemDTO;
import com.ecom.cartmanagementservice.dto.ResponseDTO;
import com.ecom.cartmanagementservice.exception.CartAlreadyExistsException;
import com.ecom.cartmanagementservice.exception.CartNotFoundException;
import com.ecom.cartmanagementservice.exception.OrderItemNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface CartManagementService {
    public ResponseDTO createCart(UUID customerId) throws CartAlreadyExistsException;
    public ResponseDTO getCart(UUID customerId) throws CartNotFoundException;
    public ResponseDTO addItemToCart(UUID customerId, OrderItemDTO itemDTO) throws CartNotFoundException;
    public ResponseDTO removeItemFromCart(UUID customerId, UUID OrderItemId) throws CartNotFoundException, OrderItemNotFoundException;
    public ResponseDTO orderItems(UUID customerId) throws CartNotFoundException;
    public ResponseDTO updateItemCount(UUID customerId, UUID OrderItemId, int count) throws Exception;

}
