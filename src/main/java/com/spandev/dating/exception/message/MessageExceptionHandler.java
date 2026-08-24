package com.spandev.dating.exception.message;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(700)
@ControllerAdvice
public class MessageExceptionHandler {

    @ExceptionHandler(SelfMessageException.class)
    public ResponseEntity<ServerResponse<Void>> handleSelfMessage(SelfMessageException e) {

        log.warn("Отправка сообщения самому себе не поддерживается: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.SELF_MESSAGE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MessageTooLongException.class)
    public ResponseEntity<ServerResponse<Void>> handleSMessageTooLong(MessageTooLongException e) {

        log.warn("Длина сообщения превышает допустимый максимум: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.MSG_TOO_LONG_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MessageReactionLimitReachedException.class)
    public ResponseEntity<ServerResponse<Void>> handleMessageReactionLimitReached(MessageReactionLimitReachedException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.MESSAGE_REACTION_LIMIT_REACHED);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ReactionAlreadyExistsException.class)
    public ResponseEntity<ServerResponse<Void>> handleReactionAlreadyExists(ReactionAlreadyExistsException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.REACTION_ALREADY_EXISTS);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EditingWindowClosedException.class)
    public ResponseEntity<ServerResponse<Void>> handleEditingWindowClosed(EditingWindowClosedException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.EDITING_WINDOW_CLOSED);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(OtherUserMessageDeleteException.class)
    public ResponseEntity<ServerResponse<Void>> handleOtherUserMessageDelete(OtherUserMessageDeleteException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.OTHER_USER_MESSAGE_DELETE);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
}
