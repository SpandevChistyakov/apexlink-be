package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.ComplaintProcessService;
import com.spandev.dating.adminService.iface.PhotoDescriptionModerationService;
import com.spandev.dating.adminService.iface.PhotoModerationService;
import com.spandev.dating.adminService.iface.VideoModerationService;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.photoDescription.ProcessDescriptionDto;
import com.spandev.dating.dto.moderation.video.ProcessVideoDto;
import com.spandev.dating.dto.ticket.ChangeFieldStatusDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UserUtil;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/moderator")
@RequiredArgsConstructor
public class ModeratorController {

    private final ComplaintProcessService complaintProcessService;

    private final UserUtil userUtil;

    private final PhotoModerationService photoModerationService;

    private final PhotoDescriptionModerationService descriptionModerationService;

    private final VideoModerationService videoModerationService;

    @RequireModerator
    @PostMapping("/changeFieldStatus")
    @Operation(description = "Изменить статус поля")
    public ResponseEntity<ServerResponse<Void>> changeFieldStatus(
            @RequestBody ChangeFieldStatusDto changeFieldStatusDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = complaintProcessService.changeFieldStatus(currentUser, changeFieldStatusDto);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/userData/{userUuid}")
    @Operation(description = "Получить данные пользователя")
    public ResponseEntity<ServerResponse<UserProfileDto>> getUserData(
            @PathVariable UUID userUuid,
            @AuthenticationPrincipal User currentUser) {

        UserProfileDto response = userUtil.getUserProfileDto(userUuid, currentUser);
        ServerResponse<UserProfileDto> res =
                new ServerResponse<UserProfileDto>()
                        .setPayload(response)
                        .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/blockPhoto/{id}")
    @Operation(description = "Заблокировать фото")
    public ResponseEntity<ServerResponse<Void>> blockPhoto(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {

        photoModerationService.blockPhoto(id, currentUser);
        ServerResponse<Void> res = new ServerResponse<Void>().setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/unblockPhoto/{id}")
    @Operation(description = "Разблокировать фото")
    public ResponseEntity<ServerResponse<Void>> unblockPhoto(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {

        photoModerationService.unblockPhoto(id, currentUser);
        ServerResponse<Void> res = new ServerResponse<Void>().setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/processDescription")
    @Operation(description = "Заблокировать/разблокировать описание фото")
    public ResponseEntity<ServerResponse<Void>> processDescription(
            @RequestBody ProcessDescriptionDto request,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> res = descriptionModerationService.processDescription(request, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/processVideo")
    @Operation(description = "Заблокировать/разблокировать видео пользователя")
    public ResponseEntity<ServerResponse<Void>> processVideo(
            @RequestBody @Valid ProcessVideoDto request,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> res = videoModerationService.processVideo(request, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
