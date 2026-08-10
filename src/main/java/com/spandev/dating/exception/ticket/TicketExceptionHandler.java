package com.spandev.dating.exception.ticket;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(900)
@ControllerAdvice
public class TicketExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ServerResponse<Void>> handleAccessDenied(AccessDeniedException e) {

        log.warn("Access to ticket messages is denied: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.MESSAGES_ACCESS_DENIED);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(WrongTicketTypeException.class)
    public ResponseEntity<ServerResponse<Void>> handleWrongTicketType(WrongTicketTypeException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.MESSAGES_ACCESS_DENIED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
