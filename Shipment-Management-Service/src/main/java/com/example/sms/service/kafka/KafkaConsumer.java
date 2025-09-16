package com.example.sms.service.kafka;

import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.entity.Shipment;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @KafkaListener(topics = "order", groupId = "order-group")
    public void consumeOrderEvent(ShipmentRequestDTO order) {
        System.out.println("📦 Order event received: " );

    }
}
