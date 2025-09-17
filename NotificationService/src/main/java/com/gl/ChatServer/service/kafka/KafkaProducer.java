package com.gl.ChatServer.service.kafka;

import com.gl.ChatServer.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducer {
    @Autowired
    KafkaTemplate<String, Message> kafkaTemplate;

    public void sendMessageToTopic(Message message){
        kafkaTemplate.send("notification",message);
    }

}
