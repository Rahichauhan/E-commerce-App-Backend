package com.ecommerce.UserManagementService.clients;

import com.ecommerce.UserManagementService.dto.InventoryRequestDTO;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "inventory",url = "http://localhost:8082" , path = "/api/inventory")
public interface InventoryClient {
    @PostMapping
    ResponseDTO addInventory(@RequestBody InventoryRequestDTO dto);

    @PutMapping("/{productId}")
    ResponseDTO updateInventory(@PathVariable UUID productId,
                                @RequestBody InventoryRequestDTO dto);

    @GetMapping("/{productId}")
    ResponseDTO getInventory(@PathVariable UUID productId);

    @GetMapping
    ResponseDTO getAllInventories();

    @DeleteMapping("/{productId}")
    ResponseDTO deleteInventory(@PathVariable UUID productId);

    @PutMapping("/increase/{productId}")
    ResponseDTO increaseQuantity(@PathVariable UUID productId,
                                 @RequestParam int quantity);

    @PutMapping("/decrease/{productId}")
    ResponseDTO decreaseQuantity(@PathVariable UUID productId,
                                 @RequestParam int quantity);

}
