package com.spandev.dating.exception.moderation;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.photo.*;
import com.spandev.dating.model.InteractionUserResponse;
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
}