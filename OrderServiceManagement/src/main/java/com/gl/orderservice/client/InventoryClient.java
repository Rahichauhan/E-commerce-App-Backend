package com.gl.orderservice.client;

import com.gl.orderservice.dto.ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@FeignClient(name = "inventory",url = "http://localhost:8082")
public interface InventoryClient {

    @GetMapping("api/inventory/{productId}")
    ResponseEntity<ResponseDTO> getInventoryDetails(@PathVariable UUID productId);

    @PutMapping("api/inventory/decrease/{productId}")
    void decreaseQuantity(@PathVariable UUID productId, @RequestParam int quantity);

    @PutMapping("api/inventory/increase/{inventoryId}")
    void increaseQuantity(@PathVariable UUID inventoryId, @RequestParam int quantity);
}
