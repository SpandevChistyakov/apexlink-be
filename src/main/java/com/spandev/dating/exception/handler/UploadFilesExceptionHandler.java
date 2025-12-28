package com.spandev.dating.exception.handler;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.*;
import com.spandev.dating.service.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.security.NoSuchAlgorithmException;

@Slf4j
@ControllerAdvice
public class UploadFilesExceptionHandler {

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

    @ExceptionHandler(GetBytesException.class)
    public ResponseEntity<ServerResponse<Void>> handleGetBytesException(GetBytesException e) {
        log.error("GetBytesException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.FILE_READ_ERROR);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoSuchAlgorithmException.class)
    public ResponseEntity<ServerResponse<Void>> handleNoSuchAlgorithmException(NoSuchAlgorithmException e) {
        log.error("NoSuchAlgorithmException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.NO_SUCH_ALGORITHM_EXCEPTION);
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

    @ExceptionHandler(PhotoAlreadyMainException.class)
    public ResponseEntity<ServerResponse<Void>> handlePhotoAlreadyMain(PhotoAlreadyMainException e) {
        log.warn("Photo already main: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PHOTO_ALREADY_MAIN_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(OnlyOnePhotoException.class)
    public ResponseEntity<ServerResponse<Void>> handleOnlyOnePhoto(OnlyOnePhotoException e) {
        log.warn("Only one photo error: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ONLY_ONE_PHOTO_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    // ======================
    // РЕСУРСЫ НЕ НАЙДЕНЫ (404)
    // ======================

    @ExceptionHandler(PhotoNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handlePhotoNotFound(PhotoNotFoundException e) {
        log.warn("Photo not found: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PHOTO_NOT_FOUND_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    // ======================
    // ОШИБКИ РАЗМЕРА ФАЙЛОВ (413)
    // ======================

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ServerResponse<Void>> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.warn("MaxUploadSizeExceededException: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.FILE_SIZE_EXCEEDED);
        return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
    }

    // ======================
    // ОШИБКИ ОПИСАНИЯ ФОТО (400)
    // ======================

    @ExceptionHandler({
            PhotoDescriptionEmptyException.class,
            PhotoDescriptionLengthException.class,
            PhotoDescriptionSymbolsException.class
    })
    public ResponseEntity<ServerResponse<Void>> handlePhotoDescriptionValidation(Exception e) {
        Status status = determineValidationStatus(e);
        log.warn("Photo description validation failed: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(status);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ======================
    // ВСЕ ОСТАЛЬНЫЕ ОШИБКИ (500)
    // ======================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServerResponse<Void>> handleGenericException(Exception e) {
        log.error("Unhandled exception during file upload: {}", e.getMessage(), e);
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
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