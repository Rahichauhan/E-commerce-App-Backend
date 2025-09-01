package com.gl.ChatServer.controller;

import com.gl.ChatServer.model.Message;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
public class MessageController {

//    @MessageMapping("/messages")
//    @SendTo("/topic/messages")
//    public Message notifyAll(Message message) throws InterruptedException {
//        Thread.sleep(500);
//        System.out.println("Message controller called");
//        return new Message(HtmlUtils.htmlEscape(message.getContext()));
//    }

    @MessageExceptionHandler
    @SendTo("/topic/errors")
    public String handleException(Exception ex) {
        return "Error: " + ex.getMessage();
    }
}
