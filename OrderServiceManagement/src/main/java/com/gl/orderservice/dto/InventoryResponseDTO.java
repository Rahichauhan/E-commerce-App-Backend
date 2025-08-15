package com.gl.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponseDTO {
    private UUID inventoryId;
    private String productName;
    private String productDesc;
    private int quantityAvailable;
    private double price;
    private LocalDate lastUpdated;
}
