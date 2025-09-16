package com.gl.ChatServer.service.kafka;

import com.gl.ChatServer.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumer {
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @KafkaListener(topics = "notification",groupId = "group1")
    public void notifyAll(Message message){
        simpMessagingTemplate.convertAndSend("/topic/messages",message);
    }
}
