package com.spandev.dating.exception.user;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.nio.file.AccessDeniedException;

@Slf4j
@Order(400)
@ControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleUserNotFound(UserNotFoundException e) {

        log.warn("Не могу найти пользователя: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.USER_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(UserAlreadyFavoriteException.class)
    public ResponseEntity<ServerResponse<Integer>> handleUserAlreadyFavorite(UserAlreadyFavoriteException e) {

        log.warn("Пользователь уже в списке избранного. {}", e.getMessage());
        ServerResponse<Integer> response = new ServerResponse<Integer>()
                .setStatus(Status.USER_ALREADY_IN_FAVORITE_LIST);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FavoriteLimitReachedException.class)
    public ResponseEntity<ServerResponse<Integer>> handleFavoriteLimitReached(FavoriteLimitReachedException e) {

        log.warn("Лимит избранного достигнут. {}", e.getMessage());
        ServerResponse<Integer> response = new ServerResponse<Integer>()
                .setStatus(Status.FAVORITE_LIMIT_REACHED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccountDeactivatedException.class)
    public ResponseEntity<ServerResponse<AuthResponse>> handleAccountDeactivated(AccountDeactivatedException e) {

        log.warn("Пользователь удалён. {}", e.getMessage());
        ServerResponse<AuthResponse> response = new ServerResponse<AuthResponse>()
                .setStatus(Status.USER_ACCOUNT_DELETED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(SelfPunishException.class)
    public ResponseEntity<ServerResponse<Void>> handleSelfPunish(SelfPunishException e) {

        log.warn("Самого себя добавлять в ЧС запрещено. {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.SELF_PUNISH_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateSelfDeleteException.class)
    public ResponseEntity<ServerResponse<Void>> handleUserAlreadyDeleted(DuplicateSelfDeleteException e) {

        log.warn("Duplicate self delete attempt. User UUID: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.DUPLICATE_SELF_DELETE_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UserDeletedException.class)
    public ResponseEntity<ServerResponse<UserProfileDto>> handleUserDeleted(UserDeletedException e) {

        log.error("User deleted. User UUID: {}", e.getMessage());
        ServerResponse<UserProfileDto> response = new ServerResponse<UserProfileDto>()
                .setPayload(null)
                .setStatus(Status.USER_DELETED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ServerResponse<Void>> handleAccessDenied(AccessDeniedException e) {

        log.error("Access denied: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.ACCESS_DENIED);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

}
