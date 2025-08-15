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
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<ResponseDTO> addInventory(@RequestBody @Valid InventoryRequestDTO dto) {
        InventoryResponseDTO response = inventoryService.addInventory(dto);
        ResponseDTO result = new ResponseDTO("Inventory created successfully", response, HttpStatus.CREATED, LocalDateTime.now());
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PutMapping("/{inventoryId}")
    public ResponseEntity<ResponseDTO> updateInventory(
            @PathVariable UUID inventoryId,
            @RequestBody @Valid InventoryRequestDTO dto) {
        InventoryResponseDTO updated = inventoryService.updateInventory(inventoryId, dto);
        ResponseDTO response = new ResponseDTO("Inventory updated", updated, HttpStatus.OK, LocalDateTime.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{inventoryId}")
    public ResponseEntity<ResponseDTO> getInventory(@PathVariable UUID inventoryId) {
        InventoryResponseDTO dto = inventoryService.getInventoryById(inventoryId);
        return ResponseEntity.ok(new ResponseDTO("Inventory fetched", dto, HttpStatus.OK, LocalDateTime.now()));
    }

    @GetMapping
    public ResponseEntity<ResponseDTO> getAllInventories() {
        List<InventoryResponseDTO> list = inventoryService.getAllInventories();
        return ResponseEntity.ok(new ResponseDTO("All inventory data", list, HttpStatus.OK, LocalDateTime.now()));
    }

    @DeleteMapping("/{inventoryId}")
    public ResponseEntity<ResponseDTO> deleteInventory(@PathVariable UUID inventoryId) {
        inventoryService.deleteInventory(inventoryId);
        return ResponseEntity.ok(new ResponseDTO("Inventory deleted", null, HttpStatus.OK, LocalDateTime.now()));
    }

    @PutMapping("/increase/{inventoryId}")
    public ResponseEntity<ResponseDTO> increaseQuantity(@PathVariable UUID inventoryId, @RequestParam int quantity) {
        InventoryResponseDTO dto = inventoryService.increaseQuantity(inventoryId, quantity);
        return ResponseEntity.ok(new ResponseDTO("Quantity increased", dto, HttpStatus.OK, LocalDateTime.now()));
    }

    @PutMapping("/decrease/{inventoryId}")
    public ResponseEntity<ResponseDTO> decreaseQuantity(@PathVariable UUID inventoryId, @RequestParam int quantity) {
        InventoryResponseDTO dto = inventoryService.decreaseQuantity(inventoryId, quantity);
        return ResponseEntity.ok(new ResponseDTO("Quantity decreased", dto, HttpStatus.OK, LocalDateTime.now()));
    }
}
