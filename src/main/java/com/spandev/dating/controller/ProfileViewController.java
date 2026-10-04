package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireActiveVerifiedAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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

    @Value("${app.founder-id}")
    private long founderId;

    /**
     * Эндпоинт для обработки просмотра профиля и отправки
     * уведомления владельцу профиля
     */
    @RequireActiveVerifiedAppUser
    @PostMapping("/{profileOwnerUuid}/view")
    public ResponseEntity<ServerResponse<Void>> viewProfile(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID profileOwnerUuid) {

        if (currentUser.getId() != founderId) {

            ServerResponse<Void> response = profileViewService.handleNewView(currentUser, profileOwnerUuid);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        return new ResponseEntity<>(new ServerResponse<Void>().setStatus(Status.SUCCESS), HttpStatus.OK);
    }
}
