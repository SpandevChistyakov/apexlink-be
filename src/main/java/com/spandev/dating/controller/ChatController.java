package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.annotation.RequireVerifiedActiveAppUser;
import com.spandev.dating.dto.ChatMuteDto;
import com.spandev.dating.dto.ChatMuteRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ChatService;
import com.spandev.dating.service.iface.MuteService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@Validated
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final MuteService muteService;

    private final ChatService chatService;

    @RequireVerifiedActiveAppUser
    @PostMapping("/muteChat")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Заглушить конкретный чат", description = "Заглушить конкретный чат")
    public void muteChat(@RequestBody @Valid ChatMuteRequest muteRequest, @AuthenticationPrincipal User currentUser) {

        log.debug("""
                        
                        About to mute chat.
                        User: {},
                        ChatMate: {},
                        Interval: {}
                        """,
                currentUser.getUuidId(),
                muteRequest.getChatId(),
                muteRequest.getInterval() == null ? "Навсегда" : muteRequest.getInterval().toString()
        );

        muteService.muteChat(muteRequest, currentUser);
    }

    @RequireVerifiedActiveAppUser
    @PostMapping("/unmuteChat")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Включить уведомления конкретного чата", description = "Включить уведомления конкретного чата")
    public void unmuteChat(@RequestBody @Valid ChatMuteRequest muteRequest, @AuthenticationPrincipal User currentUser) {

        log.debug("""
                        
                        About to unmute chat.
                        User: {},
                        ChatMate: {}
                        """,
                currentUser.getUuidId(),
                muteRequest.getChatId()
        );

        muteService.unmuteChat(muteRequest, currentUser);
    }

    @RequireAppUser
    @GetMapping("/muted")
    @Operation(summary = "Получить данные по заглушенным чатам", description = "Получить данные по заглушенным чатам")
    public ResponseEntity<List<ChatMuteDto>> getMutedChats(
            @AuthenticationPrincipal User currentUser
    ) {

        log.debug("""
                        
                        About to get muted chats data.
                        User: {},
                        """,
                currentUser.getUuidId()
        );

        List<ChatMuteDto> res = muteService.getMutedChats(currentUser);
        return ResponseEntity.ok(res);
    }

    @RequireAppUser
    @PostMapping("/clear/{chatId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Очистить чат", description = "Очистить чат")
    public void clearChat(
            @PathVariable @NotNull(message = "chatId cannot be null") UUID chatId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("About to clear chat. Chat mate UUID: {}, user UUID: {}", chatId, currentUser.getUuidId());

        chatService.clearChat(chatId, currentUser);
    }
}