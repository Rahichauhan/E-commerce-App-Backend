package com.ecom.cartmanagementservice.dto;

import com.ecom.cartmanagementservice.model.OrderItem;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CartDTO {

    private UUID cartId;

    @NotNull(message = "UUID cannot be null")
    private UUID userId;

    @Valid
    private List<OrderItemDTO> orderItemList;
}
