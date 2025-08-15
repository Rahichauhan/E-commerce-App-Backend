package com.example.sms.controller;

import com.example.sms.client.OrderClient;
import com.example.sms.dto.ResponseDTO;
import com.example.sms.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
public class OrderController {

    @Autowired
    private OrderClient client;

    @PutMapping("/api/orders/{orderId}/setStatus")
    public ResponseEntity<ResponseDTO> setOrderStatus(
            @PathVariable @NotNull UUID orderId,
            @RequestParam @NotNull ShipmentStatus status) {
        return client.setOrderStatus(orderId, status);
    }
}
