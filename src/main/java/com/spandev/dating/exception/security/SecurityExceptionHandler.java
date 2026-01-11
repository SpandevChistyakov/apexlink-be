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

    @ExceptionHandler(PasswordNotValidException.class)
    public ResponseEntity<ServerResponse<Void>> handlePasswordNotValid(PasswordNotValidException e) {

        log.warn("Невалидный пароль: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_NOT_VALID_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ChangePassRequestIsActiveException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangePassRequestIsActive(ChangePassRequestIsActiveException e) {

        log.warn("У пользователя есть активный запрос на изменение пароля: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_PASSWORD_REQUEST_ACTIVE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmptyPasswordException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmptyPassword(EmptyPasswordException e) {

        log.warn("Пароль не может быть пустым: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.EMPTY_PASSWORD_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmptyEndsPasswordException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmptyEndsPassword(EmptyEndsPasswordException e) {

        log.warn("Пароль не начинаться или заканчиваться пробелом: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.EMPTY_ENDS_PASSWORD_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PasswordLengthNotValidException.class)
    public ResponseEntity<ServerResponse<Void>> handlePasswordLengthNotValid(PasswordLengthNotValidException e) {

        log.warn("Некорректная длина пароля. Должно быть от 8 до 128 символов: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_LENGTH_NOT_VALID_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PasswordContainsNotValidSymbolsException.class)
    public ResponseEntity<ServerResponse<Void>> handlePasswordContainsNotValidSymbols(PasswordContainsNotValidSymbolsException e) {

        log.warn("Пароль содержит недопустимые символы: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_CONTAINS_NOT_VALID_SYMBOLS_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ChangePasswordTokenNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangePasswordTokenNotFound(ChangePasswordTokenNotFoundException e) {

        log.warn("Токен отсутствует: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_PASSWORD_TOKEN_NOT_FOUND_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ChangePasswordTokenExpiredException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangePasswordTokenExpired(ChangePasswordTokenExpiredException e) {

        log.warn("Срок действия токена истёк: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_PASSWORD_TOKEN_EXPIRED_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.GONE);
    }

    @ExceptionHandler(ChangePasswordRequestCompleteException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangePasswordRequestComplete(ChangePasswordRequestCompleteException e) {

        log.warn("Запрос не найден или работа с ним завершена: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.CHANGE_PASSWORD_REQUEST_COMPLETE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.GONE);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ServerResponse<Void>> handleInvalidTokenException(InvalidTokenException e) {

        log.warn("Токен недействителен: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_CHANGE_TOKEN_ALREADY_USED);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ChangePasswordRequestTokenAlreadyUsedException.class)
    public ResponseEntity<ServerResponse<Void>> handleChangePasswordRequestTokenAlreadyUsed(ChangePasswordRequestTokenAlreadyUsedException e) {

        log.warn("Работа с запросом завершена: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.PASSWORD_CHANGE_TOKEN_ALREADY_USED);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

}