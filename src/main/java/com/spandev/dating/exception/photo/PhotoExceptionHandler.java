package com.spandev.dating.exception.photo;

import com.spandev.dating.dto.ServerResponse;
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
@Order(200)
@ControllerAdvice
public class PhotoExceptionHandler {

    @ExceptionHandler(UserHasNoPhotoException.class)
    public ResponseEntity<ServerResponse<UserPhotoUrl>> handleUserHasNoPhoto(UserHasNoPhotoException e) {

        log.warn("Пользователь еще не загрузил фото: {}", e.getMessage());
        ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>()
                .setPayload(null)
                .setStatus(Status.USER_HAS_NO_PHOTO);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MainPhotoNotFoundException.class)
    public ResponseEntity<InteractionUserResponse> handleMainPhotoNotFound(MainPhotoNotFoundException e) {

        log.warn("Не могу найти главное фото пользователя: {}", e.getMessage());
        return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(PhotoNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handlePhotoNotFound(PhotoNotFoundException e) {

        log.warn("Photo not found: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PHOTO_NOT_FOUND_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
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

    @ExceptionHandler({
            PhotoDescriptionEmptyException.class,
            PhotoDescriptionLengthException.class,
            PhotoDescriptionSymbolsException.class
    })
    public ResponseEntity<ServerResponse<Void>> handlePhotoDescriptionValidation(Exception e) {

        Status status = determineValidationStatus(e);
        log.warn("Photo description validation failed: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(status);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotCorrectImageException.class)
    public ResponseEntity<ServerResponse<Void>> handleNotCorrectImageException(NotCorrectImageException e) {

        log.warn("Некорректный файл: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.DATA_VALIDATION_ERROR);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ModerationNeededException.class)
    public ResponseEntity<ServerResponse<Void>> handleModerationNeeded(ModerationNeededException e) {

        log.warn("Фото не может быть главным: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.MODERATION_NEEDED);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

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