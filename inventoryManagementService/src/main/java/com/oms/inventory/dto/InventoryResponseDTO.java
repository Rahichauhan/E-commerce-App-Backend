package com.oms.inventory.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponseDTO {
    private UUID inventoryId;
    private UUID productId;
    private String productName;
    private String productDesc;
    private int quantityAvailable;
    private double price;
    private LocalDate lastUpdated;
}
