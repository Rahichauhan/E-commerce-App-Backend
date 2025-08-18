package com.ecom.cartmanagementservice;

import com.ecom.cartmanagementservice.dto.CartDTO;
import com.ecom.cartmanagementservice.dto.OrderItemDTO;
import com.ecom.cartmanagementservice.dto.ResponseDTO;
import com.ecom.cartmanagementservice.exception.CartAlreadyExistsException;
import com.ecom.cartmanagementservice.exception.CartNotFoundException;
import com.ecom.cartmanagementservice.exception.OrderItemNotFoundException;
import com.ecom.cartmanagementservice.model.Cart;
import com.ecom.cartmanagementservice.model.OrderItem;
import com.ecom.cartmanagementservice.repository.CartRepository;
import com.ecom.cartmanagementservice.repository.OrderItemRepository;
import com.ecom.cartmanagementservice.service.CartManagementServiceIMPL;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class CartTestsFailure {
    private static final ModelMapper modelMapper = new ModelMapper();

    @Mock
    private CartRepository cartRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private CartManagementServiceIMPL service;


    @Test
    public void createCartThatAlreadyExists() {
        UUID customerID = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Cart cart = new Cart();
        cart.setUserId(customerID);
        cart.setCartId(cartId);

        when(cartRepository.findByUserId(customerID)).thenReturn(cart);

        Assertions.assertThrows(CartAlreadyExistsException.class,()->service.createCart(customerID));
    }

    @Test
    public void getCartWhichDoesNotExists() throws CartAlreadyExistsException, CartNotFoundException {
        UUID customerID = UUID.randomUUID();

        when(cartRepository.findByUserId(customerID)).thenReturn(null);

        Assertions.assertThrows(CartNotFoundException.class,()->service.getCart(customerID));
    }

    @Test
    public void updateItemCountFailure() throws Exception {
        UUID customerID = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        int count = -10;

        OrderItem orderItem = new OrderItem(orderId,UUID.randomUUID(),"Demo",1,new BigDecimal(100));
        OrderItemDTO orderItemDTO = modelMapper.map(orderItem, OrderItemDTO.class);

        Cart response = new Cart();
        response.setUserId(customerID);
        response.setOrderItemList(new ArrayList<>());
        response.setOrderItemList(List.of(orderItem));

        CartDTO cartDTO = modelMapper.map(response,CartDTO.class);
        cartDTO.setOrderItemList(List.of(orderItemDTO));

        when(cartRepository.findByUserId(customerID)).thenReturn(response);
        when(orderItemRepository.findById(orderId)).thenReturn(Optional.of(orderItem));

        Assertions.assertThrows(Exception.class,()->service.updateItemCount(customerID,orderId,count));
    }

    @Test
    public void updateItemCountFailureOrderNotFound() throws Exception {
        UUID customerID = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID searchOrderId = UUID.randomUUID();
        int count = 10;

        OrderItem orderItem = new OrderItem(orderId,UUID.randomUUID(),"Demo",1,new BigDecimal(100));
        OrderItemDTO orderItemDTO = modelMapper.map(orderItem, OrderItemDTO.class);

        Cart response = new Cart();
        response.setUserId(customerID);
        response.setOrderItemList(new ArrayList<>());

        CartDTO cartDTO = modelMapper.map(response,CartDTO.class);
        cartDTO.setOrderItemList(List.of(orderItemDTO));


        when(cartRepository.findByUserId(customerID)).thenReturn(response);
        when(orderItemRepository.findById(any(UUID.class))).thenReturn(Optional.of(orderItem));

        Assertions.assertThrows(OrderItemNotFoundException.class,()->service.updateItemCount(customerID,searchOrderId,count));
    }
}
