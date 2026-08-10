package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.DataContainer;
import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @RequireAppUser
    @GetMapping
    @Operation(description = "Получить уведомления")
    public ResponseEntity<DataContainer<NotificationDto>> getUserNotifications(
            @ParameterObject Pageable pageable,
            @AuthenticationPrincipal User currentUser
    ) {

        DataContainer<NotificationDto> res = notificationService.getUserNotifications(currentUser, pageable);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping("/{notificationId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(description = "Отметить уведомление прочитанным")
    public void setNotificationChecked(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal User currentUser
    ) {

        log.debug("About to set notification checked. ID: {}", notificationId);
        notificationService.setNotificationChecked(notificationId, currentUser);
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
