package com.example.sms.service.kafka;

import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.entity.Shipment;
import com.example.sms.service.ShipmentManagementService;
import com.example.sms.service.ShipmentManagementServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {

    @Autowired
    private ShipmentManagementService shipmentManagementService;

    @KafkaListener(topics = "order_create", groupId = "shipment-group")
    public void consumeOrderEvent(ShipmentRequestDTO order) {
        shipmentManagementService.addShipmentDetails(order);

    }

}
