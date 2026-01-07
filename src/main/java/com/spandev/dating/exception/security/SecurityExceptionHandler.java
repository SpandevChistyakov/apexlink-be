package com.spandev.dating.exception.security;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(300)
@ControllerAdvice
public class SecurityExceptionHandler {

    @ExceptionHandler(PasswordNotCorrectException.class)
    public ResponseEntity<ServerResponse<Void>> handlePasswordNotCorrect(PasswordNotCorrectException e) {

        log.warn("Неверный пароль: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_NOT_CORRECT_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

}