package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireVerifiedAppUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ProfileViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileViewController {

    private final ProfileViewService profileViewService;

    /**
     * Эндпоинт для обработки просмотра профиля и отправки
     * уведомления владельцу профиля
     */
    @RequireVerifiedAppUser
    @PostMapping("/{profileOwnerUuid}/view")
    public ResponseEntity<?> viewProfile(@AuthenticationPrincipal User currentUser, @PathVariable UUID profileOwnerUuid) {

        try {

            profileViewService.handleNewView(currentUser, profileOwnerUuid);
            return ResponseEntity.ok().build();

        } catch (Exception e) {

            log.error("ОШИБКА! {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
