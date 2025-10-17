package com.spandev.dating.controller;

import com.spandev.dating.ws.ClientMessage;
import com.spandev.dating.ws.ServerMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.util.HtmlUtils;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final ServerMessage serverMessage;

    @MessageMapping("/message")
    @SendTo("/topic/messages")
    public ServerMessage handleMessage(ClientMessage message) {

        String response = "Сервер получил: " + HtmlUtils.htmlEscape(message.getContent());
        serverMessage.setContent(response);

        return serverMessage;
    }
}
