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

import javax.swing.text.html.Option;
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
public class CartTestsSuccess {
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
    public void createCartSuccessfully() throws CartAlreadyExistsException {
        UUID customerID = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Cart cart = new Cart();
        cart.setUserId(customerID);
        cart.setCartId(cartId);

        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);

        when(mapper.map(any(Cart.class),eq(CartDTO.class))).thenReturn(cartDTO);
        when(cartRepository.save(any())).thenReturn(cart);
        when(cartRepository.findByUserId(customerID)).thenReturn(null);

        ResponseDTO responseDTO = service.createCart(customerID);
        Assertions.assertEquals(cartId,((CartDTO) responseDTO.getData()).getCartId());
    }

    @Test
    public void getCartWhichExists() throws CartAlreadyExistsException, CartNotFoundException {
        UUID customerID = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Cart cart = new Cart();
        cart.setUserId(customerID);
        cart.setCartId(cartId);
        cart.setOrderItemList(new ArrayList<>());

        CartDTO cartDTO = modelMapper.map(cart,CartDTO.class);

        when(mapper.map(any(Cart.class),eq(CartDTO.class))).thenReturn(cartDTO);
        when(cartRepository.findByUserId(customerID)).thenReturn(cart);

        ResponseDTO responseDTO = service.getCart(customerID);
        Assertions.assertEquals(cartId,((CartDTO) responseDTO.getData()).getCartId());
    }

    @Test
    public void addItemToCartSuccessfully() throws CartNotFoundException {
        UUID customerID = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        Cart cart = new Cart();
        cart.setUserId(customerID);
        cart.setCartId(cartId);
        cart.setOrderItemList(new ArrayList<>());

        OrderItem orderItem = new OrderItem(UUID.randomUUID(),UUID.randomUUID(),"Demo",1,new BigDecimal(100));
        OrderItemDTO orderItemDTO = modelMapper.map(orderItem, OrderItemDTO.class);

        Cart response = new Cart();
        response.setUserId(customerID);
        response.setCartId(cartId);
        response.setOrderItemList(new ArrayList<>());
        response.setOrderItemList(List.of(orderItem));

        CartDTO cartDTO = modelMapper.map(response,CartDTO.class);
        cartDTO.setOrderItemList(List.of(orderItemDTO));

        when(mapper.map(any(OrderItem.class), eq(OrderItemDTO.class))).thenReturn(orderItemDTO);
        when(mapper.map(any(OrderItemDTO.class), eq(OrderItem.class))).thenReturn(orderItem);
        when(mapper.map(any(Cart.class),eq(CartDTO.class))).thenReturn(cartDTO);
        when(cartRepository.save(any())).thenReturn(response);
        when(cartRepository.findByUserId(customerID)).thenReturn(cart);

        ResponseDTO responseDTO = service.addItemToCart(customerID,orderItemDTO);
        Assertions.assertEquals(cartId,((CartDTO) responseDTO.getData()).getCartId());
        Assertions.assertEquals(1,((CartDTO) responseDTO.getData()).getOrderItemList().size());
    }

    @Test
    public void removeItemFromCartSuccessfully() throws CartNotFoundException, OrderItemNotFoundException {
        UUID customerID = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        Cart cart = new Cart();
        cart.setUserId(customerID);
        cart.setOrderItemList(new ArrayList<>());

        OrderItem orderItem = new OrderItem(orderId,UUID.randomUUID(),"Demo",1,new BigDecimal(100));
        OrderItemDTO orderItemDTO = modelMapper.map(orderItem, OrderItemDTO.class);

        Cart response = new Cart();
        response.setUserId(customerID);
        response.setOrderItemList(new ArrayList<>());
        response.setOrderItemList(List.of(orderItem));

        CartDTO cartDTO = modelMapper.map(response,CartDTO.class);
        cartDTO.setOrderItemList(List.of(orderItemDTO));

        when(mapper.map(any(Cart.class),eq(CartDTO.class))).thenReturn(cartDTO);
        when(cartRepository.save(any())).thenReturn(cart);
        when(cartRepository.findByUserId(customerID)).thenReturn(response);
        when(orderItemRepository.findById(orderId)).thenReturn(Optional.of(orderItem));

        ResponseDTO responseDTO = service.removeItemFromCart(customerID,orderId);
        Assertions.assertEquals(0,((CartDTO) responseDTO.getData()).getOrderItemList().size());
    }

    @Test
    public void updateItemCountSuccessfully() throws Exception {
        UUID customerID = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        int count = 100;

        OrderItem orderItem = new OrderItem(orderId,UUID.randomUUID(),"Demo",count,new BigDecimal(100));
        OrderItemDTO orderItemDTO = modelMapper.map(orderItem, OrderItemDTO.class);

        Cart response = new Cart();
        response.setUserId(customerID);
        response.setOrderItemList(new ArrayList<>());
        response.setOrderItemList(List.of(orderItem));

        CartDTO cartDTO = modelMapper.map(response,CartDTO.class);
        cartDTO.setOrderItemList(List.of(orderItemDTO));

        when(mapper.map(any(OrderItem.class), eq(OrderItemDTO.class))).thenReturn(orderItemDTO);

        when(mapper.map(any(Cart.class),eq(CartDTO.class))).thenReturn(cartDTO);
        when(cartRepository.findByUserId(customerID)).thenReturn(response);
        when(orderItemRepository.findById(orderId)).thenReturn(Optional.of(orderItem));

        ResponseDTO responseDTO = service.updateItemCount(customerID,orderId,count);
        Assertions.assertEquals(count,((CartDTO) responseDTO.getData()).getOrderItemList().get(0).getQuantity());
    }



}
