package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @RequireAppUser
    @GetMapping
    @Operation(description = "Получить уведомления пользователя")
    public ResponseEntity<ServerResponse<List<NotificationDto>>> getUserNotifications(
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<NotificationDto>> res = notificationService.getUserNotifications(currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireAppUser
    @GetMapping("/setAllRead")
    @Operation(description = "Отметить все уведомления пользователя как прочитанные")
    public ResponseEntity<ServerResponse<Void>> setAllRead(
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<Void> res = notificationService.setAllRead(currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
