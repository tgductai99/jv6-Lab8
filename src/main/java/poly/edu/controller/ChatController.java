package poly.edu.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import poly.edu.model.ChatMessage;
import poly.edu.service.OnlineUserService;
@Controller
public class ChatController {

    private final OnlineUserService service;
    private final SimpMessagingTemplate template;

    public ChatController(OnlineUserService service, SimpMessagingTemplate template) {
        this.service = service;
        this.template = template;
    }

    // JOIN USER
    @MessageMapping("/username")
    public void join(@Payload ChatMessage msg) {

        service.add(msg.getFrom());

        ChatMessage response = new ChatMessage();
        response.setType("JOIN");
        response.setContent(String.join(",", service.getAll()));

        template.convertAndSend("/topic/users", response);
    }

    // CHAT
    @MessageMapping("/simple-chat")
    @SendTo("/topic/simple-chat")
    public ChatMessage chat(ChatMessage msg) {
        msg.setType("CHAT");
        return msg;
    }

    // LEAVE (gọi từ frontend khi disconnect)
    @MessageMapping("/leave")
    public void leave(@Payload ChatMessage msg) {

        service.remove(msg.getFrom());

        ChatMessage response = new ChatMessage();
        response.setType("LEAVE");
        response.setContent(String.join(",", service.getAll()));

        template.convertAndSend("/topic/users", response);
    }
}