package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.messages.ChatMessagesResponse;
import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.dto.messages.ChatRequestParams;
import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ChatService;
import com.spandev.dating.service.iface.UserMessageService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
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
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final UserMessageService messageService;

    private final ChatService chatService;

    @PostMapping
    @RequireAppUser
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Обработка сообщения", description = "Эндпоинт для отправки сообщения")
    public void sendMessage(@RequestBody @Valid MessageDto msgDto, @AuthenticationPrincipal User currentUser) {

        log.debug("""
                        
                        About to send message.
                        ClientMessageId: {},
                        Sender: {},
                        Recipient: {}
                        """,
                msgDto.getClientMessageId(),
                currentUser.getUuidId(),
                msgDto.getChatId()
        );

        messageService.processMessage(msgDto, currentUser);
    }

    @PatchMapping
    @RequireAppUser
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Редактирование сообщения", description = "Эндпоинт для редактирования сообщения")
    public void editMessage(@RequestBody @Valid MessageDto msgDto, @AuthenticationPrincipal User currentUser) {

        log.debug("""
                        
                        About to edit message.
                        ClientMessageId: {},
                        Sender: {},
                        Recipient: {}
                        """,
                msgDto.getClientMessageId(),
                currentUser.getUuidId(),
                msgDto.getChatId()
        );

        messageService.processEditMessage(msgDto, currentUser);
    }

    /**
     * Метод возвращает данные для боковой панели в интерфейсе чатов - данные пользователей,
     * чат с которыми уже инициирован.
     * Параметр chatId нужен в том случае, если сообщений в чате еще нет. Т.е. если текущий
     * пользователь хочет инициировать чат. Далее в сервисе, если в результате нет данных
     * пользователя с UUID = chatId, то они дополнительно подгружаются
     *
     * @param chatId - UUID пользователя, чат с которым открывается на фронте. Может быть NULL,
     *               если текущий пользователь кликает просто на "Сообщения" и переходит в интерфейс чата
     *               без выбора конкретного собеседника
     */
    @RequireAppUser
    @GetMapping("/asideChatsPreview")
    @Operation(summary = "Получить список превью сообщений", description = "Получить список превью сообщений")
    public ResponseEntity<List<ChatPreview>> getChatPreviewList(
            @RequestParam(required = false) UUID chatId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("About to get chat previews. User: {}", currentUser.getUuidId());
        List<ChatPreview> resList = chatService.getChatPreviewList(currentUser, chatId);

        return ResponseEntity.ok(resList);
    }

    @RequireAppUser
    @GetMapping
    @Operation(summary = "Получить сообщения чата", description = "Получить сообщения чата")
    public ResponseEntity<ChatMessagesResponse> getMessages(
            @ParameterObject @Valid ChatRequestParams params,
            @AuthenticationPrincipal User currentUser) {

        log.debug("""
                        
                        About to get chat messages.
                        User: {},
                        ChatId: {},
                        Cursor: {}
                        """,
                currentUser.getUuidId(),
                params.getChatId(),
                params.getCursor()
        );
        ChatMessagesResponse chatData = messageService.getChatMessages(params, currentUser);

        return ResponseEntity.ok(chatData);
    }

    @RequireAppUser
    @GetMapping("/unread/total")
    @Operation(summary = "Получить общее количество непрочитанных сообщений пользователя",
            description = "Получить общее количество непрочитанных сообщений пользователя")
    public ResponseEntity<Integer> getUnreadTotal(@AuthenticationPrincipal User currentUser) {

        log.debug("About to get unread messages count. User: {}", currentUser.getUuidId());
        int totalUnread = messageService.getUnreadTotal(currentUser);

        return ResponseEntity.ok(totalUnread);
    }

    @RequireAppUser
    @PostMapping("/{chatId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Отметить сообщения чата как прочитанные", description = "Отметить сообщения чата как прочитанные")
    public void setMessagesRead(
            @PathVariable @NotNull(message = "chatId cannot be null") UUID chatId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("Marking messages as read. User: {}, ChatId: {}", currentUser.getUuidId(), chatId);
        messageService.setMessagesRead(chatId, currentUser);
    }

    @RequireAppUser
    @DeleteMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Удалить сообщение", description = "Удалить сообщение")
    public void deleteMessage(
            @RequestParam @NotNull(message = "clientMessageId cannot be null") UUID clientMessageId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("About to mark message as deleted. ClientMessageId: {}, user UUID: {}",
                clientMessageId, currentUser.getUuidId());

        messageService.deleteMessage(clientMessageId, currentUser);
    }

    @RequireAppUser
    @PostMapping("/clearChat/{chatId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Очистить чат", description = "Очистить чат")
    public void clearChat(
            @PathVariable @NotNull(message = "chatId cannot be null") UUID chatId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("About to clear chat. Chat mate UUID: {}, user UUID: {}", chatId, currentUser.getUuidId());

        messageService.clearChat(chatId, currentUser);
    }
}