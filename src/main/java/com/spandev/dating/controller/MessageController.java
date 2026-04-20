package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.LikeService;
import com.spandev.dating.service.iface.MessageService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    @Operation(summary = "Обработка сообщения", description = "Эндпоинт для отправки сообщения")
    public ResponseEntity<ServerResponse<Void>> sendMessage(
            @RequestBody MessageDto msgDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.SUCCESS);
        messageService.processMessage(msgDto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}