package com.spandev.dating.exception.moderation;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(800)
@ControllerAdvice
public class ModerationExceptionHandler {

    @ExceptionHandler(ContentRejectedException.class)
    public ResponseEntity<ServerResponse<UserPhotoUrl>> handleContentRejected(ContentRejectedException e) {

        log.warn("Content rejected: {}", e.getMessage());
        ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>()
                .setPayload(null)
                .setStatus(Status.CONTENT_REJECTED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ModerationNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleModerationNotFound(ModerationNotFoundException e) {

        log.warn("Запись в таблице модерации не найдена: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setPayload(null)
                .setStatus(Status.MODERATION_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TextChangedException.class)
    public ResponseEntity<ServerResponse<Void>> handleModerationNotFound(TextChangedException e) {

        log.warn("Содержимое поля было изменено: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setPayload(null)
                .setStatus(Status.TEXT_CHANGED);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }
}