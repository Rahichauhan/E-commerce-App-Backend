package com.oms.inventory.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRequestDTO {
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotBlank(message = "Product description is required")
    private String productDesc;

    @PositiveOrZero(message = "Quantity must be >= 0")
    private int quantityAvailable;

    @Positive(message = "Price must be > 0")
    private double price;
}
