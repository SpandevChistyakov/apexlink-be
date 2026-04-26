package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ChatService;
import com.spandev.dating.service.iface.UserMessageService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final UserMessageService messageService;

    private final ChatService chatService;

    @PostMapping
    @Operation(summary = "Обработка сообщения", description = "Эндпоинт для отправки сообщения")
    public ResponseEntity<ServerResponse<Void>> sendMessage(
            @RequestBody MessageDto msgDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.SUCCESS);
        messageService.processMessage(msgDto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/chatPreview")
    @Operation(summary = "Получить список превью сообщений", description = "Получить список превью сообщений")
    public ResponseEntity<ServerResponse<List<ChatPreview>>> getChatPreviewList(@AuthenticationPrincipal User currentUser) {

        List<ChatPreview> resList = chatService.getChatPreviewList(currentUser);

        ServerResponse<List<ChatPreview>> response = new ServerResponse<List<ChatPreview>>()
                .setPayload(resList)
                .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}