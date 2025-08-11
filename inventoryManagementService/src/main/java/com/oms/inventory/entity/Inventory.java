package com.oms.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID inventoryId;

    private UUID productId;
    private String productName;
    private String productDesc;
    private int quantityAvailable;
    private double price;
    private LocalDate lastUpdated;

    public void decreaseItem(int quantity) {
        this.quantityAvailable -= quantity;
    }

    public void increaseItem(int quantity) {
        this.quantityAvailable += quantity;
    }

    public boolean isAvailable() {
        return quantityAvailable > 0;
    }
}
