package com.gl.orderservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipmentRequestDTO {

    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotBlank(message = "Address is Required")
    private String address;
}
