package com.oms.inventory.service;

import com.oms.inventory.dto.InventoryRequestDTO;
import com.oms.inventory.dto.InventoryResponseDTO;

import java.util.List;
import java.util.UUID;

public interface InventoryService {
    InventoryResponseDTO addInventory(InventoryRequestDTO dto);
    InventoryResponseDTO updateInventory(UUID inventoryId, InventoryRequestDTO dto);
    InventoryResponseDTO getInventoryById(UUID inventoryId);
    List<InventoryResponseDTO> getAllInventories();
    void deleteInventory(UUID inventoryId);
    InventoryResponseDTO increaseQuantity(UUID inventoryId, int quantity);
    InventoryResponseDTO decreaseQuantity(UUID inventoryId, int quantity);
}
