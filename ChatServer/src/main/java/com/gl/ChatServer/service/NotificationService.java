package com.gl.ChatServer.service;

import com.gl.ChatServer.dto.ResponseDTO;
import com.gl.ChatServer.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationService {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    public ResponseDTO notifyAll(Message message){
        simpMessagingTemplate.convertAndSend("/topic/messages",message);
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setMessage("Notification Sent Successfully");
        responseDTO.setStatus(HttpStatus.OK);
        responseDTO.setTimestamp(LocalDateTime.now());
        System.out.println("NOtification sent to all");
        return responseDTO;
    }
}
