package com.gl.orderservice.service;


import com.gl.orderservice.dto.OrderRequestDTO;
import com.gl.orderservice.dto.OrderResponseDTO;
import com.gl.orderservice.dto.ResponseDTO;
import com.gl.orderservice.dto.ShipmentDTO;
import com.gl.orderservice.enums.OrderStatus;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    ResponseDTO createOrder(OrderRequestDTO requestDTO);
    ResponseDTO getOrderById(UUID orderId);
    ResponseDTO getOrdersByCustomerId(UUID customerId);
    ResponseDTO getAllOrders();
    ResponseDTO cancelOrder(UUID orderId);
    void setOrderStatus(UUID orderId, OrderStatus status);
    ResponseDTO buildResponse(String message, Object data, HttpStatus status);
}

