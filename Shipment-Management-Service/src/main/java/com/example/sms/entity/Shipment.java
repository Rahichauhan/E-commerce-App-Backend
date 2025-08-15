package com.example.sms.entity;

import com.example.sms.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name="shipment")
@NoArgsConstructor
@AllArgsConstructor
public class Shipment {

    @Id
    @Column(name = "shipment_id", updatable = false, nullable = false)
    private UUID shipmentId;

    @NotNull(message = "OrderId cannot be null")
    @Column(name="order_id", unique=true)
    private UUID orderId;


    @NotNull(message = "Shipment date cannot be null")
    @Column(name = "shipment_date", nullable = false)
    private LocalDateTime shipmentDate;

    @NotNull(message = "Estimated arrival cannot be null")
    @Column(name = "estimated_arrival", nullable = false)
    private LocalDateTime estimatedArrival;

    @NotNull(message = "Shipped to address cannot be null")
    @Column(name = "shipped_to_address", nullable = false, length = 255)
    private String shippedToAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_status", nullable = false, length = 50)
    private ShipmentStatus shipmentStatus;


    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

}
