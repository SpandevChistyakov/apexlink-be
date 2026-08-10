package com.spandev.dating.exception.support;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(101)
@ControllerAdvice
public class SupportExceptionHandler {

    @ExceptionHandler(SupportRequestAccessDeniedException.class)
    public ResponseEntity<ServerResponse<Void>> handleSupportRequestAccessDenied(SupportRequestAccessDeniedException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.SUPPORT_REQUEST_ACCESS_DENIED);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

}