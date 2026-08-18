package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.messages.PostReactionDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.MessageReactionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@Validated
@RequestMapping("/api/messageReaction")
@RequiredArgsConstructor
public class ReactionController {

    private final MessageReactionService reactionService;

    @RequireAppUser
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Оставить реакцию на сообщение", description = "Оставить реакцию на сообщение")
    public void sendReaction(
            @RequestBody @Valid PostReactionDto reactionDto,
            @AuthenticationPrincipal User currentUser) {

        log.debug("""
                
                Sending reaction to message
                ClientMessageId: {},
                User: {}
                """, reactionDto.getClientMessageId(), currentUser.getUuidId());
        reactionService.sendReaction(reactionDto, currentUser);
    }

    @RequireAppUser
    @DeleteMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Удалить реакцию на сообщение", description = "Удалить реакцию на сообщение")
    public void deleteEmoji(
            @RequestParam UUID clientMessageId,
            @RequestParam UUID chatId,
            @RequestParam Long emojiId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("""
                
                Deleting reaction to message
                EmojiId: {},
                User: {}
                """, emojiId, currentUser.getUuidId());
        reactionService.deleteReaction(clientMessageId, chatId, emojiId, currentUser);
    }
}