package com.gl.orderservice.client;

import com.gl.orderservice.config.FeignClientConfig;
import com.gl.orderservice.dto.ResponseDTO;
import com.gl.orderservice.dto.ShipmentDTO;
import jakarta.validation.constraints.NotNull;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "shipment",url = "http://localhost:8080")
public interface ShipmentClient {

    @PostMapping("api/shipment/addShipmentDetails")
    void startShipment(@RequestBody ShipmentDTO shipmentDTO);

    @PutMapping("/api/shipment/cancelShipment/{orderId}")
    ResponseEntity<ResponseDTO> cancelShipment(@PathVariable @NotNull UUID orderId);

    @GetMapping("/api/shipment/fetchShipmentDetails/order/{orderId}")
    ResponseEntity<ResponseDTO> fetchShipmentByOrderId(@PathVariable @NotNull UUID orderId);
}
