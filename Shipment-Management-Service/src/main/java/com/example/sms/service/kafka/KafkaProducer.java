package com.example.sms.service.kafka;



import com.example.sms.entity.Shipment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {
    @Autowired
    KafkaTemplate<String, Shipment> kafkaTemplate;

    public void sendMessageToTopic(Shipment message){
        kafkaTemplate.send("shipment",message);
    }

}