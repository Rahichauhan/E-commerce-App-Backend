package com.oms.inventory.service;

import com.oms.inventory.dto.InventoryRequestDTO;
import com.oms.inventory.dto.InventoryResponseDTO;

import java.util.List;
import java.util.UUID;

public interface InventoryService {
    InventoryResponseDTO addInventory(InventoryRequestDTO dto);
    InventoryResponseDTO updateInventory(UUID productId, InventoryRequestDTO dto);
    InventoryResponseDTO getInventoryByProductId(UUID productId);
    List<InventoryResponseDTO> getAllInventories();
    void deleteInventory(UUID productId);
    InventoryResponseDTO increaseQuantity(UUID productId, int quantity);
    InventoryResponseDTO decreaseQuantity(UUID productId, int quantity);
}
