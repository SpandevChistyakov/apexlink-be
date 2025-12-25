package com.spandev.dating.exception.handler;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.NotCorrectImageException;
import com.spandev.dating.service.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class FileExceptionHandler {

    @ExceptionHandler(NotCorrectImageException.class)
    public ResponseEntity<ServerResponse<Void>> handleNotCorrectImageException(NotCorrectImageException e) {

        log.warn("Некорректный файл: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.DATA_VALIDATION_ERROR);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}
