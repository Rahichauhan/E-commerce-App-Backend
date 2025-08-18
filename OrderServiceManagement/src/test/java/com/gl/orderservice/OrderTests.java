package com.gl.orderservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gl.orderservice.client.InventoryClient;
import com.gl.orderservice.client.ShipmentClient;
import com.gl.orderservice.dto.*;
import com.gl.orderservice.entity.Order;
import com.gl.orderservice.entity.OrderItem;
import com.gl.orderservice.enums.OrderStatus;
import com.gl.orderservice.enums.PaymentMode;
import com.gl.orderservice.enums.PaymentStatus;
import com.gl.orderservice.exception.InsufficientStockException;
import com.gl.orderservice.exception.ResourceNotFoundException;
import com.gl.orderservice.repository.OrderRepository;
import com.gl.orderservice.service.OrderServiceImpl;
import com.gl.orderservice.util.DTOMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderTests{

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private DTOMapper dtoMapper;
    @Mock
    private InventoryClient inventoryClient;
    @Mock
    private ShipmentClient shipmentClient;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private UUID customerId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createOrder_success() {
        // Arrange
        UUID inventoryId = UUID.randomUUID();
        OrderItemRequestDTO itemDTO = new OrderItemRequestDTO(inventoryId, "Test Product", 2, BigDecimal.valueOf(100.0));

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(UUID.randomUUID());
        request.setPaymentMode(PaymentMode.CARD);
        request.setTotalAmount(BigDecimal.valueOf(200.0));
        request.setAddress("Test Address");
        request.setItems(List.of(itemDTO));

        // ✅ Updated InventoryResponseDTO
        InventoryResponseDTO inventoryResponse = new InventoryResponseDTO(
                inventoryId,
                "Test Product",
                "Test Desc",
                10,
                100.0,
                LocalDate.now()
        );

        ResponseDTO responseDTO = new ResponseDTO("OK", inventoryResponse, HttpStatus.OK, LocalDateTime.now());
        when(inventoryClient.getInventoryDetails(inventoryId))
                .thenReturn(ResponseEntity.ok(responseDTO));
        when(objectMapper.convertValue(any(), eq(InventoryResponseDTO.class)))
                .thenReturn(inventoryResponse);

        Order savedOrder = Order.builder()
                .id(UUID.randomUUID())
                .customerId(request.getCustomerId())
                .address("Test Address")
                .totalAmount(BigDecimal.valueOf(200.0))
                .build();
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setId(savedOrder.getId());
        when(dtoMapper.convertToDto(any(Order.class), eq(OrderResponseDTO.class)))
                .thenReturn(orderResponseDTO);

        ResponseDTO result = orderService.createOrder(request);

        assertNotNull(result);
        assertEquals("Order placed successfully", result.getMessage());
        assertEquals(HttpStatus.CREATED, result.getStatus());
        assertTrue(result.getData() instanceof OrderResponseDTO);

        verify(inventoryClient, times(1)).getInventoryDetails(inventoryId);
        verify(inventoryClient, times(1)).decreaseQuantity(inventoryId, 2);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_insufficientStock_throwsException() {

        UUID inventoryId = UUID.randomUUID();
        OrderItemRequestDTO itemDTO = new OrderItemRequestDTO(inventoryId, "Test Product", 5, BigDecimal.valueOf(100.0));

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(UUID.randomUUID());
        request.setPaymentMode(PaymentMode.CARD);
        request.setTotalAmount(BigDecimal.valueOf(500.0));
        request.setAddress("Test Address");
        request.setItems(List.of(itemDTO));

        InventoryResponseDTO inventoryResponse = new InventoryResponseDTO(
                inventoryId,
                "Test Product",
                "Test Desc",
                2,         // only 2 available
                100.0,
                LocalDate.now()
        );

        ResponseDTO responseDTO = new ResponseDTO("OK", inventoryResponse, HttpStatus.OK, LocalDateTime.now());
        when(inventoryClient.getInventoryDetails(inventoryId))
                .thenReturn(ResponseEntity.ok(responseDTO));
        when(objectMapper.convertValue(any(), eq(InventoryResponseDTO.class)))
                .thenReturn(inventoryResponse);

        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(request));
    }


    @Test
    void testGetOrdersByCustomerId_Success() {
        // Arrange
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(customerId);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.PLACED);
        order.setPaymentMode(PaymentMode.CARD);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setTotalAmount(BigDecimal.valueOf(1000));
        order.setAddress("123 Test Street");

        List<Order> orders = Collections.singletonList(order);

        OrderResponseDTO dto = OrderResponseDTO.builder()
                .id(order.getId())
                .customerId(customerId)
                .orderDate(order.getOrderDate())
                .orderStatus(OrderStatus.PLACED)
                .paymentMode(PaymentMode.CARD)
                .paymentStatus(PaymentStatus.PAID)
                .totalAmount(BigDecimal.valueOf(1000))
                .address("123 Test Street")
                .items(Collections.singletonList(new OrderItemResponseDTO()))
                .build();

        when(orderRepository.findByCustomerId(customerId)).thenReturn(orders);
        when(dtoMapper.convertToDto(order, OrderResponseDTO.class)).thenReturn(dto);

        // Act
        ResponseDTO response = orderService.getOrdersByCustomerId(customerId);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals("Orders fetched for customer successfully", response.getMessage());

        List<OrderResponseDTO> responseList = (List<OrderResponseDTO>) response.getData();
        assertEquals(1, responseList.size());
        assertEquals(dto.getCustomerId(), responseList.get(0).getCustomerId());
        assertEquals(dto.getTotalAmount(), responseList.get(0).getTotalAmount());
        assertEquals(dto.getAddress(), responseList.get(0).getAddress());

        verify(orderRepository, times(1)).findByCustomerId(customerId);
        verify(dtoMapper, times(1)).convertToDto(order, OrderResponseDTO.class);
    }

    @Test
    void testGetOrdersByCustomerId_NoOrdersFound() {
        // Arrange
        when(orderRepository.findByCustomerId(customerId)).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByCustomerId(customerId));
        verify(orderRepository, times(1)).findByCustomerId(customerId);
    }



}

