package com.ecommerce.UserManagementService.controller;

import com.ecommerce.UserManagementService.clients.InventoryClient;
import com.ecommerce.UserManagementService.dto.InventoryRequestDTO;
import com.ecommerce.UserManagementService.dto.ResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Validated
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "http://localhost:5173")
public class InventoryController {
    @Autowired
    private InventoryClient inventoryClient;

    @PostMapping
    public ResponseEntity<ResponseDTO> addInventory(@RequestBody @Valid InventoryRequestDTO dto) {
        return ResponseEntity.ok(inventoryClient.addInventory(dto));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ResponseDTO> updateInventory(@PathVariable UUID productId,
                                                       @RequestBody @Valid InventoryRequestDTO dto) {
        return ResponseEntity.ok(inventoryClient.updateInventory(productId, dto));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ResponseDTO> getInventory(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryClient.getInventory(productId));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO> getAllInventories() {
        return ResponseEntity.ok(inventoryClient.getAllInventories());
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ResponseDTO> deleteInventory(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryClient.deleteInventory(productId));
    }

    @PutMapping("/increase/{productId}")
    public ResponseEntity<ResponseDTO> increaseQuantity(@PathVariable UUID productId,
                                                        @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryClient.increaseQuantity(productId, quantity));
    }

    @PutMapping("/decrease/{productId}")
    public ResponseEntity<ResponseDTO> decreaseQuantity(@PathVariable UUID productId,
                                                        @RequestParam int quantity) {
        return ResponseEntity.ok(inventoryClient.decreaseQuantity(productId, quantity));
    }

}
