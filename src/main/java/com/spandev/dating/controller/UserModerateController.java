package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.UserAppealRequestService;
import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.util.FieldModerationStatsUtil;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/moderation")
@RequiredArgsConstructor
public class UserModerateController {

    private final FieldModerationStatsUtil fieldModerationStatsUtil;

    private final UserAppealRequestService appealRequestService;

    @RequireAppUser
    @GetMapping("/fieldStats")
    @Operation(description = "Получить статус модерации полей профиля, включая поля автопортрета")
    public ResponseEntity<ServerResponse<FieldModerationStatsDto>> getStats(@AuthenticationPrincipal User currentUser) {

        ServerResponse<FieldModerationStatsDto> res = new ServerResponse<FieldModerationStatsDto>().setStatus(Status.SUCCESS);
        FieldModerationStatsDto dto = fieldModerationStatsUtil.getStats(currentUser.getUuidId());
        res.setPayload(dto);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping("/appeal/{fieldName}")
    @Operation(description = "Оспорить решения модерации по названию поля")
    public ResponseEntity<ServerResponse<Void>> fieldAppealRequest(
            @PathVariable String fieldName,
            @AuthenticationPrincipal User currentUser) {

        appealRequestService.fieldAppealRequest(currentUser, fieldName);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping("/appeal/photoDescription/{photoId}")
    @Operation(description = "Оспорить решения модерации по описанию фото. По photoId")
    public ResponseEntity<ServerResponse<Void>> photoDescriptionAppealRequest(
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser) {

        appealRequestService.photoDescriptionAppealRequest(currentUser, photoId);

        return ResponseEntity.noContent().build();
    }


    /**
     * С фронта не вызывается пока не будет автомодерации
     */
    @RequireAppUser
    @PostMapping("/appeal/photo/{photoId}")
    @Operation(description = "Оспорить решения модерации фото. По photoId")
    public ResponseEntity<ServerResponse<Void>> photoAppealRequest(
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser) {

        appealRequestService.photoAppealRequest(currentUser, photoId);

        return ResponseEntity.noContent().build();
    }

    /**
     * С фронта не вызывается пока не будет автомодерации
     */
    @RequireAppUser
    @PostMapping("/appeal/video/{videoId}")
    @Operation(description = "Оспорить решения модерации видео. По videoId")
    public ResponseEntity<ServerResponse<Void>> videoAppealRequest(
            @PathVariable Long videoId,
            @AuthenticationPrincipal User currentUser) {

        appealRequestService.videoGreetingAppealRequest(currentUser, videoId);

        return ResponseEntity.noContent().build();
    }

}
