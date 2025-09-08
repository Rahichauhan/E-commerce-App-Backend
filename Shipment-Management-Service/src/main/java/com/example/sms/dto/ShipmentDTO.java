package com.example.sms.dto;

import com.example.sms.enums.ShipmentStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShipmentDTO {

    private UUID shipmentId;

    @NotNull(message = "Order ID must not be null")
    private UUID orderId;

    @NotNull(message = "Shipment date must not be null")
    @FutureOrPresent(message = "Shipment date must be present or in the future")
    private LocalDateTime shipmentDate;

    @NotNull(message = "Estimated arrival date must not be null")
    @FutureOrPresent(message = "Estimated arrival date must be present or in the future")
    private LocalDateTime estimatedArrival;

    @NotBlank(message = "Shipped to address must not be blank")
    private String shippedToAddress;

    @NotNull(message = "Shipment status must not be null")
    private ShipmentStatus shipmentStatus;


    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
