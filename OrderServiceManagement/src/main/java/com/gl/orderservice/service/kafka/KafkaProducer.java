package com.gl.orderservice.service.kafka;

import com.gl.orderservice.dto.ShipmentDTO;
import com.gl.orderservice.entity.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {
 @Autowired
 KafkaTemplate<String, ShipmentDTO> kafkaTemplate;
 public void sendDataToTopic(ShipmentDTO shipmentDTO)
 {
     kafkaTemplate.send("order_create",shipmentDTO);
 }
}
