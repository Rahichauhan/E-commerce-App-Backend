package com.gl.orderservice.controller;

import com.gl.orderservice.client.ShipmentClient;
import com.gl.orderservice.dto.OrderRequestDTO;
import com.gl.orderservice.dto.OrderResponseDTO;
import com.gl.orderservice.dto.ResponseDTO;
import com.gl.orderservice.dto.ShipmentDTO;
import com.gl.orderservice.enums.OrderStatus;
import com.gl.orderservice.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class OrderController {

    private final ShipmentClient shipmentClient;
    private final OrderService orderService;

    // ✅ Create Order and trigger shipment
    @PostMapping("/createOrder")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO orderRequestDTO) {
        ResponseDTO createdOrder = orderService.createOrder(orderRequestDTO);
        OrderResponseDTO responseDTO = (OrderResponseDTO) createdOrder.getData();

        // Call shipment service via Feign client
//        ShipmentDTO shipmentDTO = new ShipmentDTO(responseDTO.getId(), responseDTO.getAddress());
//        shipmentClient.startShipment(shipmentDTO);

        return ResponseEntity.ok(createdOrder);
    }

    // ✅ Get Order by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<ResponseDTO> getOrderById(@PathVariable @NotNull UUID orderId) {
        ResponseDTO order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    // ✅ Get Orders by Customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ResponseDTO> getOrdersByCustomerId(@PathVariable @NotNull UUID customerId) {
        ResponseDTO orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(orders);
    }

    // ✅ Get all orders (Admin only)
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ResponseDTO> getAllOrders() {
        ResponseDTO orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // ✅ Cancel an order
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasAuthority('USER')")
    public ResponseEntity<ResponseDTO> cancelOrder(@PathVariable @NotNull UUID orderId) {
        ResponseDTO cancelledOrder = orderService.cancelOrder(orderId);
        return ResponseEntity.ok(cancelledOrder);
    }

    // ✅ Update order status
    @PutMapping("/{orderId}/setStatus")
    public void setOrderStatus(@PathVariable @NotNull UUID orderId,
                               @RequestParam @NotNull OrderStatus status) {
        orderService.setOrderStatus(orderId, status);
    }
}
