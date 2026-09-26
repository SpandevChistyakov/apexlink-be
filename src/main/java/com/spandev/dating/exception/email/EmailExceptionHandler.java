package com.spandev.dating.exception.email;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(100)
@ControllerAdvice
public class EmailExceptionHandler {

    @ExceptionHandler(InvalidEmailException.class)
    public ResponseEntity<ServerResponse<Void>> handleInvalidEmail(InvalidEmailException e) {

        log.warn("Невалидный Email: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INVALID_EMAIL_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailAlreadyInUse(EmailAlreadyInUseException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.EMAIL_ALREADY_IN_USE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ChangeEmailRequestExistsException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangeEmailRequestExists(ChangeEmailRequestExistsException e) {

        log.warn("Есть незавершённый запрос: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.NOT_COMPLETED_REQUEST_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ChangeEmailRequestNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangeEmailRequestNotFound(ChangeEmailRequestNotFoundException e) {

        log.warn("Не могу найти запрос на изменение email: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_EMAIL_REQUEST_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(EmailChangeConfirmationCodeExpiredException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailChangeConfirmationCodeExpired(EmailChangeConfirmationCodeExpiredException e) {

        log.warn("Срок действия кода истёк: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_EMAIL_CONFIRMATION_CODE_EXPIRED);
        return new ResponseEntity<>(response, HttpStatus.REQUEST_TIMEOUT);
    }

    @ExceptionHandler(EmailChangeTokenExpiredException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailChangeTokenExpired(EmailChangeTokenExpiredException e) {

        log.warn("Срок действия токена истёк: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_EMAIL_TOKEN_EXPIRED);
        return new ResponseEntity<>(response, HttpStatus.GONE);
    }

    @ExceptionHandler(EmailChangeConfirmationCodeIncorrectException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailChangeConfirmationCodeIncorrect(EmailChangeConfirmationCodeIncorrectException e) {

        log.warn("Неверный код подтверждения. {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_EMAIL_CONFIRMATION_CODE_INCORRECT);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailChangeConfirmationTokenException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailChangeConfirmationToken(EmailChangeConfirmationTokenException e) {

        log.warn("Неверный тип токена. Ожидается токен подтверждения. {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INCORRECT_TYPE_EMAIL_CONFIRMATION_TOKEN);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AttemptsCountExceededException.class)
    public ResponseEntity<ServerResponse<Void>> handleAttemptsCountExceeded(AttemptsCountExceededException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ATTEMPTS_LIMIT_EXCEEDED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}