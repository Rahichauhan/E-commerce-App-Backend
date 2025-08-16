package com.gl.orderservice.dto;

import com.gl.orderservice.enums.OrderStatus;
import com.gl.orderservice.enums.PaymentMode;
import com.gl.orderservice.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponseDTO {
    private UUID id;
    private UUID customerId;
    private LocalDateTime orderDate;
    private OrderStatus orderStatus;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private BigDecimal totalAmount;
    private String address;
    private List<OrderItemResponseDTO> items;
}

