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
        inventory.setProductId(dto.getProductId());
        inventory.setProductName(dto.getProductName());
        inventory.setProductDesc(dto.getProductDesc());
        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setPrice(dto.getPrice());
        inventory.setLastUpdated(LocalDate.now());

        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDTO updateInventory(UUID productId, InventoryRequestDTO dto) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Product not found in inventory"));

        inventory.setProductName(dto.getProductName());
        inventory.setProductDesc(dto.getProductDesc());
        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setPrice(dto.getPrice());
        inventory.setLastUpdated(LocalDate.now());

        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDTO getInventoryByProductId(UUID productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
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
    public void deleteInventory(UUID productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Product not found"));
        inventoryRepository.delete(inventory);
    }

    @Override
    public InventoryResponseDTO increaseQuantity(UUID productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Product not found"));

        inventory.increaseItem(quantity);
        inventory.setLastUpdated(LocalDate.now());
        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    @Override
    public InventoryResponseDTO decreaseQuantity(UUID productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Product not found"));

        inventory.decreaseItem(quantity);
        inventory.setLastUpdated(LocalDate.now());
        return mapToResponseDTO(inventoryRepository.save(inventory));
    }

    private InventoryResponseDTO mapToResponseDTO(Inventory inventory) {
        return new InventoryResponseDTO(
                inventory.getInventoryId(),
                inventory.getProductId(),
                inventory.getProductName(),
                inventory.getProductDesc(),
                inventory.getQuantityAvailable(),
                inventory.getPrice(),
                inventory.getLastUpdated()
        );
    }
}
