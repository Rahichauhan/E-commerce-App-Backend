package com.oms.inventory.controller;

import com.oms.inventory.dto.*;
import com.oms.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "http://localhost:5173")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ResponseDTO> addInventory(@RequestBody @Valid InventoryRequestDTO dto) {
        InventoryResponseDTO response = inventoryService.addInventory(dto);
        ResponseDTO result = new ResponseDTO("Inventory created successfully", response, HttpStatus.CREATED, LocalDateTime.now());
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ResponseDTO> updateInventory(
            @PathVariable UUID productId,
            @RequestBody @Valid InventoryRequestDTO dto) {
        InventoryResponseDTO updated = inventoryService.updateInventory(productId, dto);
        ResponseDTO response = new ResponseDTO("Inventory updated", updated, HttpStatus.OK, LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ResponseDTO> getInventory(@PathVariable UUID productId) {
        InventoryResponseDTO dto = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(new ResponseDTO("Inventory fetched", dto, HttpStatus.OK, LocalDateTime.now()));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO> getAllInventories() {
        List<InventoryResponseDTO> list = inventoryService.getAllInventories();
        return ResponseEntity.ok(new ResponseDTO("All inventory data", list, HttpStatus.OK, LocalDateTime.now()));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ResponseDTO> deleteInventory(@PathVariable UUID productId) {
        inventoryService.deleteInventory(productId);
        return ResponseEntity.ok(new ResponseDTO("Inventory deleted", null, HttpStatus.OK, LocalDateTime.now()));
    }

    @PutMapping("/increase/{productId}")
    public ResponseEntity<ResponseDTO> increaseQuantity(@PathVariable UUID productId, @RequestParam int quantity) {
        InventoryResponseDTO dto = inventoryService.increaseQuantity(productId, quantity);
        return ResponseEntity.ok(new ResponseDTO("Quantity increased", dto, HttpStatus.OK, LocalDateTime.now()));
    }

    @PutMapping("/decrease/{productId}")
    public ResponseEntity<ResponseDTO> decreaseQuantity(@PathVariable UUID productId, @RequestParam int quantity) {
        InventoryResponseDTO dto = inventoryService.decreaseQuantity(productId, quantity);
        return ResponseEntity.ok(new ResponseDTO("Quantity decreased", dto, HttpStatus.OK, LocalDateTime.now()));
    }
}
