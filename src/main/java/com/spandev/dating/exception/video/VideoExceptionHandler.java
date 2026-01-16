package com.spandev.dating.exception.video;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.photo.PhotoDescriptionEmptyException;
import com.spandev.dating.exception.photo.PhotoDescriptionLengthException;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(500)
@ControllerAdvice
public class VideoExceptionHandler {

    // ======================
    // ОШИБКИ ВАЛИДАЦИИ (400)
    // ======================

    @ExceptionHandler(InvalidVideoException.class)
    public ResponseEntity<ServerResponse<Void>> handleInvalidVideoException(InvalidVideoException e) {

        log.warn("InvalidVideoException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INVALID_VIDEO);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(VideoDurationException.class)
    public ResponseEntity<ServerResponse<Void>> handleVideoDurationException(VideoDurationException e) {

        log.warn("VideoDurationException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.VIDEO_DURATION_EXCEEDED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ======================
    // КОНФЛИКТЫ (409)
    // ======================

    @ExceptionHandler(VideoAlreadyExistsException.class)
    public ResponseEntity<ServerResponse<Void>> handleVideoAlreadyExistsException(VideoAlreadyExistsException e) {

        log.warn("VideoAlreadyExistsException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.VIDEO_ALREADY_EXISTS);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    // ======================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ======================

    private Status determineValidationStatus(Exception e) {

        if (e instanceof PhotoDescriptionEmptyException) {
            return Status.DESCRIPTION_EMPTY_EXCEPTION;
        } else if (e instanceof PhotoDescriptionLengthException) {
            return Status.DESCRIPTION_LENGTH_EXCEPTION;
        } else {
            return Status.DESCRIPTION_SYMBOL_EXCEPTION;
        }
    }
}