package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.PhotoDescriptionModerationService;
import com.spandev.dating.adminService.iface.PhotoModerationService;
import com.spandev.dating.adminService.iface.TextModerationService;
import com.spandev.dating.adminService.iface.VideoModerationService;
import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.ticket.GuiltyUserData;
import com.spandev.dating.dto.ticket.ProcessComplaintDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ComplaintService;
import com.spandev.dating.service.util.FieldModerationStatsUtil;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;

@Slf4j
@RestController
@RequestMapping("/api/moderate")
@RequiredArgsConstructor
public class StaffModerateController {

    private final TextModerationService textModerationService;

    private final PhotoDescriptionModerationService descriptionModerationService;

    private final PhotoModerationService photoModerationService;

    private final VideoModerationService videoModerationService;

    private final ComplaintService complaintService;

    private final FieldModerationStatsUtil fieldModerationStatsUtil;


    //****************************************************************//
    //*******************  СВОБОДНЫЕ ТЕКСТЫ ПРОФИЛЯ  *****************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/textCnt")
    @Operation(description = "Получить количество текстов, ожидающих модерации")
    public ResponseEntity<ServerResponse<Integer>> getCntTextsToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = textModerationService.getCntItemsToModerate();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/text")
    @Operation(description = "Получить очередной текст для модерации")
    public ResponseEntity<ServerResponse<PendingItemDto>> getTextToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingItemDto> response = textModerationService.getTextToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/approveText")
    @Operation(description = "Одобрить текст")
    public ResponseEntity<ServerResponse<Void>> approveText(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        textModerationService.handleModerateText(currentUser, text, APPROVE);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/rejectText")
    @Operation(description = "Отклонить текст")
    public ResponseEntity<ServerResponse<Void>> rejectText(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        textModerationService.handleModerateText(currentUser, text, REJECT);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/revokeLastDecision")
    @Operation(description = "Отменить последнее решение модерации по тексту (по полю moderationId)")
    public ResponseEntity<ServerResponse<Void>> revokeLastDecision(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        textModerationService.revokeLastDecision(text);
        return new ResponseEntity<>(HttpStatus.OK);
    }


    //****************************************************************//
    //***********************  ОПИСАНИЕ ФОТО  ************************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/descriptionCnt")
    @Operation(description = "Получить количество описаний фото, ожидающих модерации")
    public ResponseEntity<ServerResponse<Integer>> getDescriptionCntToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = descriptionModerationService.getCntItemsToModerate();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/photoDescription")
    @Operation(description = "Получить очередное описание фото для модерации")
    public ResponseEntity<ServerResponse<PendingItemDto>> getPhotoDescriptionToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingItemDto> response = descriptionModerationService.getDescriptionToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/approveDescription")
    @Operation(description = "Одобрить описание фото")
    public ResponseEntity<ServerResponse<Void>> approveDescription(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        descriptionModerationService.handleModerateDescription(currentUser, text, APPROVE);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/rejectDescription")
    @Operation(description = "Отклонить описание фото")
    public ResponseEntity<ServerResponse<Void>> rejectDescription(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        descriptionModerationService.handleModerateDescription(currentUser, text, REJECT);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/revokeLastPhotoDescriptionDecision")
    @Operation(description = "Отменить последнее решение модерации по описанию фото (по полю moderationId)")
    public ResponseEntity<ServerResponse<Void>> revokeLastPhotoDescriptionDecision(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        descriptionModerationService.revokeLastDecision(text);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //****************************************************************//
    //**************************   ФОТО   ****************************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/photoCnt")
    @Operation(description = "Получить количество фото, ожидающих модерации")
    public ResponseEntity<ServerResponse<Integer>> getPhotosCntToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = photoModerationService.getCntItemsToModerate();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/photoUrl")
    @Operation(description = "Получить очередное фото для модерации")
    public ResponseEntity<ServerResponse<PendingItemDto>> getPhotosToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingItemDto> response = photoModerationService.getPhotoToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/approvePhoto")
    @Operation(description = "Одобрить фото")
    public ResponseEntity<ServerResponse<Void>> approvePhoto(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        photoModerationService.handleModeratePhoto(currentUser, itemDto, APPROVE);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/rejectPhoto")
    @Operation(description = "Заблокировать фото")
    public ResponseEntity<ServerResponse<Void>> rejectPhoto(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        photoModerationService.handleModeratePhoto(currentUser, itemDto, REJECT);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/revokeLastPhotoDecision")
    @Operation(description = "Отменить последнее решение модерации фото (по полю moderationId)")
    public ResponseEntity<ServerResponse<Void>> revokeLastPhotoDecision(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        photoModerationService.revokeLastDecision(itemDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //****************************************************************//
    //**************************  VIDEO  *****************************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/videoCnt")
    @Operation(description = "Получить количество видео, ожидающих модерации")
    public ResponseEntity<ServerResponse<Integer>> getVideosCntToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = videoModerationService.getCntItemsToModerate();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/videoUrl")
    @Operation(description = "Получить очередное видео для модерации")
    public ResponseEntity<ServerResponse<PendingItemDto>> getVideoToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingItemDto> response = videoModerationService.getVideoToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/approveVideo")
    @Operation(description = "Одобрить видео")
    public ResponseEntity<ServerResponse<Void>> approveVideo(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        videoModerationService.handleModerateVideo(currentUser, itemDto, APPROVE);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/rejectVideo")
    @Operation(description = "Заблокировать видео")
    public ResponseEntity<ServerResponse<Void>> rejectVideo(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        videoModerationService.handleModerateVideo(currentUser, itemDto, REJECT);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/revokeLastVideoDecision")
    @Operation(description = "Отменить последнее решение модерации видео (по полю moderationId)")
    public ResponseEntity<ServerResponse<Void>> revokeLastVideoDecision(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        videoModerationService.revokeLastDecision(itemDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    //****************************************************************//
    //***********************  COMPLAINTS  ***************************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/complaintsCnt")
    @Operation(description = "Получить количество жалоб, ожидающих реакции")
    public ResponseEntity<ServerResponse<Integer>> getCntComplaintsToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = complaintService.getComplaintsCnt();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/complaint")
    @Operation(description = "Получить очередную жалобу для работы")
    public ResponseEntity<ServerResponse<ProcessComplaintDto>> getComplaintToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<ProcessComplaintDto> response = complaintService.getComplaintToProcess(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/fieldStats/{userUuid}")
    @Operation(description = "Получить статус модерации полей профиля")
    public ResponseEntity<ServerResponse<FieldModerationStatsDto>> getStats(
            @PathVariable UUID userUuid,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<FieldModerationStatsDto> res = new ServerResponse<FieldModerationStatsDto>().setStatus(Status.SUCCESS);
        FieldModerationStatsDto dto = fieldModerationStatsUtil.getStats(userUuid);
        res.setPayload(dto);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
