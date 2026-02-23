package com.spandev.dating.controller;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileViewController {

    private final UserRepository userRepository;

    private final WebSocketNotificationService notificationService;

    /**
     * Эндпоинт для просмотра профиля
     * Вызывается, когда пользователь открывает чью-то анкету
     */
    @GetMapping("/{profileOwnerUuid}/view")
    public ResponseEntity<?> viewProfile(@AuthenticationPrincipal User currentUser, @PathVariable UUID profileOwnerUuid) {

        try {

            // Получаем данные просматриваемого пользователя
            User profileOwner = userRepository.findByUuidId(profileOwnerUuid).orElseThrow();

            // Отправляем уведомление владельцу профиля
            notificationService.sendProfileViewNotification(profileOwner, currentUser);

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            log.error("Error viewing profile: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
