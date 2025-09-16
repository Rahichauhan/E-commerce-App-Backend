package com.gl.ChatServer.controller;

import com.gl.ChatServer.dto.ResponseDTO;
import com.gl.ChatServer.model.Message;
import com.gl.ChatServer.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notification-service/notify")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ResponseDTO> sendNotification(@RequestBody @Valid Message message){
        ResponseDTO responseDTO = notificationService.notifyAll(message);
        return new ResponseEntity<>(responseDTO,responseDTO.getStatus());
    }
}
