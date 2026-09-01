package com.spandev.dating.exception.common;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.security.NoSuchAlgorithmException;

@Slf4j
@Order(600)
@ControllerAdvice
public class CommonExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleEntityNotFound(EntityNotFoundException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ENTITY_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<ServerResponse<Void>> handleActionNotAllowed(ActionNotAllowedException e) {

        log.warn("Action not allowed: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ACTION_NOT_ALLOWED_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ActionNotGrantedException.class)
    public ResponseEntity<ServerResponse<Void>> handleActionNotGranted(ActionNotGrantedException e) {

        log.warn("Недостаточно прав для совершения действия: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ACTION_NOT_ALLOWED_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(GetBytesException.class)
    public ResponseEntity<ServerResponse<Void>> handleGetBytesException(GetBytesException e) {

        log.error("GetBytesException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.FILE_READ_ERROR);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnknownEventTypeException.class)
    public ResponseEntity<ServerResponse<Void>> handleUnknownEventTypeException(UnknownEventTypeException e) {

        log.error("UnknownEventTypeException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.UNKNOWN_EVENT_TYPE);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TextLengthException.class)
    public ResponseEntity<ServerResponse<Void>> handleTextLengthException(TextLengthException e) {

        log.error(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.TEXT_LENGTH_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TextSymbolsException.class)
    public ResponseEntity<ServerResponse<Void>> handleTextSymbolsException(TextSymbolsException e) {

        log.error(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.TEXT_SYMBOL_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoSuchAlgorithmException.class)
    public ResponseEntity<ServerResponse<Void>> handleNoSuchAlgorithmException(NoSuchAlgorithmException e) {

        log.error("NoSuchAlgorithmException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.NO_SUCH_ALGORITHM_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ServerResponse<Void>> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {

        log.warn("MaxUploadSizeExceededException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.FILE_SIZE_EXCEEDED);
        return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> handleDataAccessException(DataAccessException e) {

        log.warn("ОШИБКА! Не могу сохранить данные: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("ОШИБКА! Не могу сохранить данные");
    }

}