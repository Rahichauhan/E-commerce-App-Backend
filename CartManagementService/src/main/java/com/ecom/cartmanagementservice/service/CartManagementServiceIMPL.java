package com.ecom.cartmanagementservice.service;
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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CartManagementServiceIMPL implements CartManagementService{
    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ModelMapper mapper;

    @Override
    public ResponseDTO createCart(UUID customerId) throws CartAlreadyExistsException {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart1 = cartRepository.findByUserId(customerId);
        if(cart1 != null){
            throw new CartAlreadyExistsException("Cart already exists", HttpStatus.BAD_REQUEST);
        }else{
            Cart cart = new Cart();
            cart.setUserId(customerId);
            cart.setOrderItemList(new ArrayList<>());
            cartRepository.save(cart);
            responseDTO.setMessage("Cart created successfully");
            responseDTO.setData(mapper.map(cart,CartDTO.class));
            responseDTO.setStatus(HttpStatus.OK);
            responseDTO.setTimestamp(LocalDateTime.now());
            return responseDTO;
        }
    }

    @Override
    public ResponseDTO getCart(UUID customerId) throws CartNotFoundException {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart = cartRepository.findByUserId(customerId);
        if(cart == null){
            throw new CartNotFoundException("Unable to find cart", HttpStatus.BAD_REQUEST);
        }else{
            // convert to DTO
            List<OrderItemDTO> oidl = cart.getOrderItemList().stream().map(item->mapper.map(item,OrderItemDTO.class)).toList();
            CartDTO cartDTO = mapper.map(cart,CartDTO.class);
            cartDTO.setOrderItemList(oidl);

            responseDTO.setMessage("Fetched cart successfully");
            responseDTO.setData(cartDTO);
            responseDTO.setStatus(HttpStatus.OK);
            responseDTO.setTimestamp(LocalDateTime.now());
            return responseDTO;
        }
    }

    @Override
    public ResponseDTO emptyCart(UUID customerId) throws CartNotFoundException {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart = cartRepository.findByUserId(customerId);
        if(cart == null){
            throw new CartNotFoundException("Unable to find cart", HttpStatus.BAD_REQUEST);
        }else{
            List<OrderItem> list = new ArrayList<>(cart.getOrderItemList());
            cart.setOrderItemList(new ArrayList<>());

            Cart cart1 = cartRepository.save(cart);
            list.stream().forEach(item->orderItemRepository.deleteById(item.getId()));
            System.out.println(cart1.getOrderItemList().size() +" This is no of items in cart");
            List<OrderItemDTO> oidl = cart.getOrderItemList().stream().map(item->mapper.map(item,OrderItemDTO.class)).toList();
            CartDTO cartDTO = mapper.map(cart,CartDTO.class);
            cartDTO.setOrderItemList(oidl);
            responseDTO.setMessage("Cart Cleared successfully");
            responseDTO.setData(cart1);
            responseDTO.setStatus(HttpStatus.OK);
            responseDTO.setTimestamp(LocalDateTime.now());
            return responseDTO;
        }
    }

    @Override
    public ResponseDTO addItemToCart(UUID customerId, OrderItemDTO itemDTO) throws CartNotFoundException {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart = cartRepository.findByUserId(customerId);
        if(cart == null){
            throw new CartNotFoundException("Unable to find cart", HttpStatus.BAD_REQUEST);
        }else{
            OrderItem orderItem = mapper.map(itemDTO,OrderItem.class);
            List<OrderItem> list = new ArrayList<>(cart.getOrderItemList());
            list.add(orderItem);
            cart.setOrderItemList(list);
            cart = cartRepository.save(cart);

            // convert to DTO
            List<OrderItemDTO> oidl = cart.getOrderItemList().stream().map(item->mapper.map(item,OrderItemDTO.class)).toList();
            CartDTO cartDTO = mapper.map(cart,CartDTO.class);
            cartDTO.setOrderItemList(oidl);

            responseDTO.setMessage("Updated cart successfully");
            responseDTO.setData(cartDTO);
            responseDTO.setStatus(HttpStatus.OK);
            responseDTO.setTimestamp(LocalDateTime.now());
            return responseDTO;
        }
    }

    @Override
    public ResponseDTO removeItemFromCart(UUID customerId, UUID OrderItemId) throws CartNotFoundException, OrderItemNotFoundException {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart = cartRepository.findByUserId(customerId);
        if(cart == null){
            throw new CartNotFoundException("Unable to find cart", HttpStatus.BAD_REQUEST);
        }else{
            OrderItem orderItem = orderItemRepository.findById(OrderItemId).orElseThrow(()->new OrderItemNotFoundException("Unable to find order item",HttpStatus.BAD_REQUEST));
            List<OrderItem> list = new ArrayList<>(cart.getOrderItemList());
            list.remove(orderItem);
            cart.setOrderItemList(list);
            Cart cart1 = cartRepository.save(cart);

            // convert to DTO
            List<OrderItemDTO> oidl = cart1.getOrderItemList().stream().map(item->mapper.map(item,OrderItemDTO.class)).toList();
            CartDTO cartDTO = mapper.map(cart1,CartDTO.class);
            cartDTO.setOrderItemList(oidl);

            orderItemRepository.delete(orderItem);
            responseDTO.setMessage("Updated cart successfully");
            responseDTO.setData(cartDTO);
            responseDTO.setStatus(HttpStatus.OK);
            responseDTO.setTimestamp(LocalDateTime.now());
            System.out.println("Removed successfully");

            return responseDTO;
        }
    }

    @Override
    public ResponseDTO updateItemCount(UUID customerId, UUID OrderItemId, int count) throws Exception {
        ResponseDTO responseDTO = new ResponseDTO();
        Cart cart = cartRepository.findByUserId(customerId);

        OrderItem item = orderItemRepository.findById(OrderItemId).orElseThrow(() -> new OrderItemNotFoundException("Unable to find order item",HttpStatus.BAD_REQUEST));
        long cnt = cart.getOrderItemList().stream().filter((i)-> i.getId().equals(item.getId())).count();
        if(cnt < 1){
            throw  new OrderItemNotFoundException("Unable to find order item: Item does not belong to the user",HttpStatus.BAD_REQUEST);
        }
        if(count <= 0){
            throw new Exception("Item Count can't be less than or equal to 0");
        }
        else{
            orderItemRepository.updateOrderItemQuantity(count,item.getId());
        }
        responseDTO = getCart(customerId);
        responseDTO.setMessage("Data updated successfully");
        return responseDTO;
    }
}
