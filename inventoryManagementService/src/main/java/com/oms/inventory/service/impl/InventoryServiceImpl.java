package com.oms.inventory.service.impl;

import com.oms.inventory.dto.InventoryRequestDTO;
import com.oms.inventory.dto.InventoryResponseDTO;
import com.oms.inventory.entity.Inventory;
import com.oms.inventory.exceptions.InventoryNotFoundException;
import com.oms.inventory.repository.InventoryRepository;
import com.oms.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Override
    public InventoryResponseDTO addInventory(InventoryRequestDTO dto) {
        Inventory inventory = new Inventory();
        inventory.setProductName(dto.getProductName());
        inventory.setProductDesc(dto.getProductDesc());
        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setPrice(dto.getPrice());
        inventory.setLastUpdated(LocalDate.now());
        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDTO updateInventory(UUID inventoryId, InventoryRequestDTO dto) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found"));

        inventory.setProductName(dto.getProductName());
        inventory.setProductDesc(dto.getProductDesc());
        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setPrice(dto.getPrice());
        inventory.setLastUpdated(LocalDate.now());

        return mapToResponseDTO(inventoryRepository.save(inventory));
    }




    @Override
    public InventoryResponseDTO getInventoryById(UUID inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found"));
        return mapToResponseDTO(inventory);
    }

    @Override
    public List<InventoryResponseDTO> getAllInventories() {
        return inventoryRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteInventory(UUID inventoryId) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found"));
        inventoryRepository.delete(inventory);
    }

    @Override
    public InventoryResponseDTO increaseQuantity(UUID inventoryId, int quantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found"));

        inventory.increaseItem(quantity);
        inventory.setLastUpdated(LocalDate.now());
        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDTO decreaseQuantity(UUID inventoryId, int quantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found"));

        inventory.decreaseItem(quantity);
        inventory.setLastUpdated(LocalDate.now());
        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    private InventoryResponseDTO mapToResponseDTO(Inventory inventory) {
        return new InventoryResponseDTO(
                inventory.getInventoryId(),
                inventory.getProductName(),
                inventory.getProductDesc(),
                inventory.getQuantityAvailable(),
                inventory.getPrice(),
                inventory.getLastUpdated()
        );
    }
}
