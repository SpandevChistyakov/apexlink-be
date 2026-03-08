package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserSessionDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserSessionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final UserSessionService sessionService;

    @GetMapping
    @Operation(description = "Получить данные всех непросроченных сессий пользователя")
    public ResponseEntity<ServerResponse<List<UserSessionDto>>> getUserSessions(
            @CookieValue(name = "refreshToken") String refreshToken,
            @AuthenticationPrincipal User currentUser) {

        log.info("Иду за данными сессий пользователя {}", currentUser.getUuidId());

        ServerResponse<List<UserSessionDto>> response = sessionService.getUserSessionData(currentUser, refreshToken);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{sessionId}")
    @Operation(description = "Удалить сессию")
    public ResponseEntity<Void> deleteUserSession(@PathVariable String sessionId, @AuthenticationPrincipal User currentUser) {

        log.info("Хочу удалить сессию {} пользователя {}", sessionId, currentUser.getUuidId());

        sessionService.deleteSession(currentUser, Long.parseLong(sessionId));

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/others/{currentSessionId}")
    @Operation(description = "Удалить все сессии, кроме текущей")
    public ResponseEntity<Void> deleteOtherSessions(@PathVariable String currentSessionId, @AuthenticationPrincipal User currentUser) {

        log.info("Хочу удалить все сессии пользователя {}, кроме текущей", currentUser.getUuidId());

        sessionService.deleteOtherSessions(currentUser, Long.parseLong(currentSessionId));

        return ResponseEntity.noContent().build();
    }
}
