package com.gl.orderservice.service.kafka;

import com.gl.orderservice.enums.OrderStatus;
import com.gl.orderservice.service.OrderService;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KafkaConsumer {
    @Autowired
    private OrderService orderService;
    @KafkaListener(topics = "shipment_status", groupId = "order-group")
    public void consumeShipmentEvent(org.apache.kafka.clients.consumer.ConsumerRecord<String, String> record) {
        UUID orderId = UUID.fromString(record.key());
        OrderStatus orderStatus = OrderStatus.valueOf(record.value());

        System.out.println("Shipment Consumer called");
        orderService.setOrderStatus(orderId, orderStatus);
    }


}
