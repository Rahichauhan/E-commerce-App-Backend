package com.gl.orderservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gl.orderservice.client.CartClient;
import com.gl.orderservice.client.InventoryClient;
import com.gl.orderservice.client.ShipmentClient;
import com.gl.orderservice.dto.*;
import com.gl.orderservice.entity.Order;
import com.gl.orderservice.entity.OrderItem;
import com.gl.orderservice.enums.OrderStatus;
import com.gl.orderservice.enums.PaymentMode;
import com.gl.orderservice.enums.PaymentStatus;
import com.gl.orderservice.exception.InsufficientStockException;
import com.gl.orderservice.exception.InvalidOrderOperationException;
import com.gl.orderservice.exception.PaymentFailedException;
import com.gl.orderservice.exception.ResourceNotFoundException;
import com.gl.orderservice.repository.OrderRepository;
import com.gl.orderservice.service.kafka.KafkaProducer;
import com.gl.orderservice.util.DTOMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
@Autowired
private KafkaProducer kafkaProducer;
    private final OrderRepository orderRepository;
    private final DTOMapper dtoMapper;
    private final InventoryClient inventoryService;
    private final ShipmentClient shipmentService;
    private final CartClient cartService;
    private final ObjectMapper objectMapper;  // Inject ObjectMapper here

    @Override
    public ResponseDTO createOrder(OrderRequestDTO requestDTO) {
        List<OrderItemRequestDTO> items = requestDTO.getItems();

        // Prepare stock check requests using inventoryId
        List<StockCheckDTO> inventoryRequests = items
                .stream()
                .map(item -> new StockCheckDTO(item.getInventoryId(), item.getQuantity(), true))
                .toList();

        // Check stock availability
        checkStock(inventoryRequests);

        List<UUID> outOfStockInventoryIds = inventoryRequests.stream()
                .filter(stock -> !stock.isInStock())
                .map(StockCheckDTO::getInventoryId)
                .toList();

        if (!outOfStockInventoryIds.isEmpty()) {
            throw new InsufficientStockException("The following inventory items have insufficient stock: " + outOfStockInventoryIds);
        }

        PaymentStatus paymentStatus = determinePaymentStatus(requestDTO.getPaymentMode());

        if (paymentStatus == PaymentStatus.FAILED) {
            throw new PaymentFailedException("Payment failed. Please try placing order again.");
        }

        // Decrease inventory stock
        for (StockCheckDTO s : inventoryRequests) {
            inventoryService.decreaseQuantity(s.getInventoryId(), s.getQuantity());
        }

        // Create new order entity
        Order order = Order.builder()
                .customerId(requestDTO.getCustomerId())
                .orderDate(LocalDateTime.now())
                .orderStatus(OrderStatus.PLACED)
                .paymentMode(requestDTO.getPaymentMode())
                .paymentStatus(paymentStatus)
                .totalAmount(requestDTO.getTotalAmount())
                .address(requestDTO.getAddress())
                .build();

        // Map order items
        List<OrderItem> orderItems = requestDTO.getItems().stream()
                .map(itemDTO -> OrderItem.builder()
                        .order(order)
                        .inventoryId(itemDTO.getInventoryId())
                        .productName(itemDTO.getProductName())
                        .quantity(itemDTO.getQuantity())
                        .price(itemDTO.getPrice())
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);


        Order savedOrder = orderRepository.save(order);


        ShipmentRequestDTO shipmentRequestDTO = new ShipmentRequestDTO();
        shipmentRequestDTO.setOrderId(savedOrder.getId());
        shipmentRequestDTO.setAddress(savedOrder.getAddress());
        System.out.println("Calling kafka");
        kafkaProducer.sendDataToTopic(shipmentRequestDTO);

        OrderResponseDTO response = dtoMapper.convertToDto(savedOrder, OrderResponseDTO.class);

        ResponseEntity<ResponseDTO> responseDTO = cartService.emptyCart(order.getCustomerId());
        System.out.println(responseDTO.getBody().getMessage());

        return buildResponse("Order placed successfully", response, HttpStatus.CREATED);
    }


    public void checkStock(List<StockCheckDTO> inventoryRequests) {
        for (StockCheckDTO s : inventoryRequests) {
            ResponseDTO responseDTO = inventoryService.getInventoryDetails(s.getInventoryId()).getBody();

            // Convert LinkedHashMap to InventoryResponseDTO
            InventoryResponseDTO inventoryDetails = objectMapper.convertValue(responseDTO.getData(), InventoryResponseDTO.class);

            if (inventoryDetails.getQuantityAvailable() < s.getQuantity()) {
                s.setInStock(false);
            }
        }
    }

    private PaymentStatus determinePaymentStatus(PaymentMode mode) {
        if (mode == PaymentMode.COD) {
            return PaymentStatus.PENDING;
        } else {
            if (Math.random() < 0.3) {
                return PaymentStatus.FAILED;
            }
            return PaymentStatus.PAID;
        }
    }

    @Override
    public ResponseDTO getOrderById(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        OrderResponseDTO response = dtoMapper.convertToDto(order, OrderResponseDTO.class);
        return buildResponse("Order fetched successfully", response, HttpStatus.OK);
    }

    @Override
    public ResponseDTO getOrdersByCustomerId(UUID customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);
        if (orders == null || orders.isEmpty()) {
            throw new ResourceNotFoundException("No orders found for customer ID: " + customerId);
        }
        List<OrderResponseDTO> responseList = orders.stream()
                .map(order -> dtoMapper.convertToDto(order, OrderResponseDTO.class))
                .collect(Collectors.toList());

        return buildResponse("Orders fetched for customer successfully", responseList, HttpStatus.OK);
    }

    @Override
    public ResponseDTO getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderResponseDTO> responseList = orders.stream()
                .map(order -> dtoMapper.convertToDto(order, OrderResponseDTO.class))
                .collect(Collectors.toList());

        return buildResponse("All orders fetched successfully", responseList, HttpStatus.OK);
    }

    @Override
    public ResponseDTO cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (order.getOrderStatus() == OrderStatus.SHIPPED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new InvalidOrderOperationException("Cannot cancel order as it is already " + order.getOrderStatus());
        }

        // increasing product quantity on cancellation
        for (OrderItem i: order.getItems()) {
            inventoryService.increaseQuantity(i.getInventoryId(), i.getQuantity());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        OrderResponseDTO response = dtoMapper.convertToDto(order, OrderResponseDTO.class);

//        // cancelling shipment
//        shipmentService.cancelShipment(orderId);
    kafkaProducer.sendOrderId(orderId);


        return buildResponse("Order and shipment cancelled successfully", response, HttpStatus.OK);
    }

    @Override
    public void setOrderStatus(UUID orderId, OrderStatus status) {

        System.out.println("Status Updated = "+status);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        order.setOrderStatus(status);

        if (order.getOrderStatus() == OrderStatus.DELIVERED && order.getPaymentMode() == PaymentMode.COD)
            order.setPaymentStatus(PaymentStatus.PAID);
        System.out.println(order.getOrderStatus());
        orderRepository.save(order);
    }
    @Override
    public ResponseDTO buildResponse(String message, Object data, HttpStatus status) {
        return ResponseDTO.builder()
                .message(message)
                .data(data)
                .status(status)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
