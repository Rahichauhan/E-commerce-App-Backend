package com.ecom.cartmanagementservice.repository;

import com.ecom.cartmanagementservice.model.OrderItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Transactional
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    @Modifying
    @Query("Update OrderItem oi set quantity = :quant where id = :pid")
    public void updateOrderItemQuantity(@Param("quant") int quantity,@Param("pid") UUID OrderItemID);
}
