package com.gl.orderservice.service.kafka;

import com.gl.orderservice.dto.ShipmentRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KafkaProducer {
 @Autowired
 private KafkaTemplate<String, ShipmentRequestDTO> kafkaTemplate;

 @Autowired
 private KafkaTemplate<String, String> stringKafkaTemplate;

 public void sendDataToTopic(ShipmentRequestDTO shipmentRequestDTO) {
  System.out.println("Kafka producer called");
  kafkaTemplate.send("order_create", shipmentRequestDTO);
 }
 public void sendOrderId(UUID orderId) {
  System.out.println("Kafka producer called with orderId");
  stringKafkaTemplate.send("order_cancel", orderId.toString());
 }
 }

