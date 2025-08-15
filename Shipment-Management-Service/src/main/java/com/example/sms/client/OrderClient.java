package com.example.sms.client;

import com.example.sms.dto.ResponseDTO;
import com.example.sms.enums.ShipmentStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "order", url = "http://localhost:8083")
public interface OrderClient {

    @PutMapping("/api/orders/{orderId}/setStatus")
    ResponseEntity<ResponseDTO> setOrderStatus(
            @PathVariable UUID orderId,
            @RequestParam ShipmentStatus status
    );
}
