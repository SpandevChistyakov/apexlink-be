package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.*;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.ticket.ComplaintsCountDto;
import com.spandev.dating.dto.ticket.ProcessTicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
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

@Slf4j
@RestController
@RequestMapping("/api/moderate")
@RequiredArgsConstructor
public class StaffModerateController {

    private final TextModerationService textModerationService;

    private final PhotoDescriptionModerationService descriptionModerationService;

    private final PhotoModerationService photoModerationService;

    private final VerificationPhotoModerationService verificationPhotoModerationService;

    private final VideoModerationService videoModerationService;

    private final ComplaintService complaintService;

    private final FieldModerationStatsUtil fieldModerationStatsUtil;

    private final UserRepository userRepository;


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
    @PostMapping("/processText")
    @Operation(description = "Одобрить / отклонить текст")
    public ResponseEntity<ServerResponse<Void>> approveText(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        textModerationService.handleModerateText(currentUser, text);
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
    @PostMapping("/processDescription")
    @Operation(description = "Одобрить / отклонить описание фото")
    public ResponseEntity<ServerResponse<Void>> approveDescription(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto text) {

        descriptionModerationService.handleModerateDescription(currentUser, text);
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
    @PostMapping("/processPhoto")
    @Operation(description = "Одобрить / отклонить фото")
    public ResponseEntity<ServerResponse<Void>> approvePhoto(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        photoModerationService.handleModeratePhoto(currentUser, itemDto);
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
    @PostMapping("/processVideo")
    @Operation(description = "Одобрить видео")
    public ResponseEntity<ServerResponse<Void>> approveVideo(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        videoModerationService.handleModerateVideo(currentUser, itemDto);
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
    public ResponseEntity<ServerResponse<ComplaintsCountDto>> getCntComplaintsToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<ComplaintsCountDto> response = complaintService.getComplaintsCnt(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/complaint")
    @Operation(description = "Получить очередную жалобу для работы")
    public ResponseEntity<ServerResponse<ProcessTicketDto>> getComplaintToModerate(
            @RequestParam boolean personalQueue,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<ProcessTicketDto> response = complaintService.getComplaintToProcess(currentUser, personalQueue);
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

    //****************************************************************//
    //*********************  ФОТО ДЛЯ ВЕРИФИКАЦИИ  *******************//
    //****************************************************************//

    @RequireModerator
    @GetMapping("/verificationPhotosCnt")
    @Operation(description = "Получить количество фото для верификации, ожидающих модерации")
    public ResponseEntity<Integer> getCntVerificationPhotosToModerate(
            @AuthenticationPrincipal User currentUser) {

        int cnt = userRepository.countPendingVerificationPhotosCnt();
        return ResponseEntity.ok(cnt);
    }

    @RequireModerator
    @GetMapping("/verificationPhotoUrl")
    @Operation(description = "Получить очередное verification фото для модерации")
    public ResponseEntity<ServerResponse<PendingItemDto>> getVerificationPhotoToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingItemDto> response = verificationPhotoModerationService.getPhotoToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/processVerificationPhoto")
    @Operation(description = "Одобрить / отклонить фото для верификации")
    public ResponseEntity<ServerResponse<Void>> processVerificationPhoto(
            @AuthenticationPrincipal User currentUser,
            @RequestBody PendingItemDto itemDto) {

        verificationPhotoModerationService.handleModeratePhoto(currentUser, itemDto);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
