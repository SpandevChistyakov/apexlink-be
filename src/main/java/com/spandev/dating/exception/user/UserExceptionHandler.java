package com.spandev.dating.exception.user;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(400)
@ControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleUserNotFound(UserNotFoundException e) {

        log.warn("Не могу найти пользователя: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.USER_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IllegalLikeException.class)
    public ResponseEntity<ServerResponse<Boolean>> handleUserNotFound(IllegalLikeException e) {

        log.warn(e.getMessage());
        ServerResponse<Boolean> response = new ServerResponse<Boolean>()
                .setStatus(Status.ILLEGAL_LIKE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}
