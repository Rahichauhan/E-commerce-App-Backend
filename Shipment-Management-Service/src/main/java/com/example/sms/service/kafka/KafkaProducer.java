package com.example.sms.service.kafka;

import com.example.sms.enums.ShipmentStatus;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KafkaProducer {
@Autowired
    private KafkaTemplate<String,String>stringKafkaTemplate;
public void sendStatus(UUID orderId, ShipmentStatus shipmentStatus)
{
    System.out.println("kafka producer called with orderId and status");
    stringKafkaTemplate.send("shipment_status",orderId.toString(),shipmentStatus.name());
}


}
