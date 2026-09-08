package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.*;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.RestrictionCategoriesDto;
import com.spandev.dating.dto.moderation.UserRestrictionDto;
import com.spandev.dating.dto.moderation.photo.BlockPhotoDto;
import com.spandev.dating.dto.moderation.photoDescription.ProcessDescriptionDto;
import com.spandev.dating.dto.moderation.video.ProcessVideoDto;
import com.spandev.dating.dto.ticket.ChangeFieldStatusDto;
import com.spandev.dating.dto.ticket.FullTicketDataForModerator;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.*;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.TicketMessageService;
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

import java.util.List;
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

    private final UserRestrictionService restrictionService;

    private final TicketMessageService messageService;

    private final TicketRepository ticketRepository;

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
    @GetMapping("/complaintData/{userUuid}/{ticketUuid}")
    @Operation(description = "Получить данные по жалобе (обновить)")
    public ResponseEntity<ServerResponse<FullTicketDataForModerator>> getUserData(
            @PathVariable UUID userUuid,
            @PathVariable UUID ticketUuid,
            @AuthenticationPrincipal User currentUser) {

        Ticket ticket = ticketRepository.findByUuidId(ticketUuid).orElseThrow();

        UserProfileDto userDto = userUtil.getUserProfileDto(userUuid, currentUser);
        List<TicketMessageDto> messageList = messageService.buildDtoList(ticketUuid, ticket.getCreatedBy());
        FullTicketDataForModerator ticketData = new FullTicketDataForModerator()
                .setMessageList(messageList)
                .setProfileDto(userDto);

        ServerResponse<FullTicketDataForModerator> res =
                new ServerResponse<FullTicketDataForModerator>()
                        .setPayload(ticketData)
                        .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/blockPhoto")
    @Operation(description = "Заблокировать фото")
    public ResponseEntity<ServerResponse<Void>> blockPhoto(
            @RequestBody BlockPhotoDto blockPhotoDto,
            @AuthenticationPrincipal User currentUser) {

        photoModerationService.blockPhoto(blockPhotoDto, currentUser);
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

    @RequireModerator
    @GetMapping("/restrictionCategories")
    @Operation(description = "Получить типы RestrictionType и DeletionType")
    public ResponseEntity<ServerResponse<RestrictionCategoriesDto>> getRestrictionCategories(
            @AuthenticationPrincipal User currentUser) {

        List<RestrictionType.RestrictionTypeDto> restrictionTypes = RestrictionType.CATEGORIES;
        List<DeletionReason.DeletionReasonDto> deletionReasonTypes = DeletionReason.CATEGORIES;

        RestrictionCategoriesDto payload = new RestrictionCategoriesDto()
                .setRestrictionTypes(restrictionTypes)
                .setReasonTypes(deletionReasonTypes);

        ServerResponse<RestrictionCategoriesDto> res =
                new ServerResponse<RestrictionCategoriesDto>()
                        .setPayload(payload)
                        .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/handleRestrictUser")
    @Operation(description = "Активировать / деактивировать пользователя")
    public ResponseEntity<ServerResponse<Void>> handleRestrictUser(
            @RequestBody @Valid UserRestrictionDto restrictionDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> res = restrictionService.handleRestrictUser(restrictionDto, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/restrictions")
    @Operation(description = "Получить типы RestrictionType и DeletionType")
    public ResponseEntity<ServerResponse<RestrictionCategoriesDto>> getRestrictions(
            @AuthenticationPrincipal User currentUser) {

        List<RestrictionType.RestrictionTypeDto> restrictionTypes = RestrictionType.CATEGORIES;
        List<DeletionReason.DeletionReasonDto> deletionReasonTypes = DeletionReason.CATEGORIES;
        List<BlockPhotoDescriptionReason.BlockPhotoDescriptionReasonDto> blockDescriptionTypes = BlockPhotoDescriptionReason.CATEGORIES;
        List<BlockPhotoReason.BlockPhotoReasonDto> blockPhotoTypes = BlockPhotoReason.CATEGORIES;
        List<BlockTextReason.BlockTextReasonDto> blockTextTypes = BlockTextReason.CATEGORIES;
        List<BlockVideoReason.BlockVideoReasonDto> blockVideoTypes = BlockVideoReason.CATEGORIES;
        List<VerificationPhotoBlockReason.BlockReasonDto> blockVerificationPhotoTypes = VerificationPhotoBlockReason.CATEGORIES;

        RestrictionCategoriesDto payload = new RestrictionCategoriesDto()
                .setRestrictionTypes(restrictionTypes)
                .setReasonTypes(deletionReasonTypes)
                .setBlockDescriptionTypes(blockDescriptionTypes)
                .setBlockPhotoTypes(blockPhotoTypes)
                .setBlockTextTypes(blockTextTypes)
                .setBlockVideoTypes(blockVideoTypes)
                .setVerificationPhotoBlockTypes(blockVerificationPhotoTypes);

        ServerResponse<RestrictionCategoriesDto> res =
                new ServerResponse<RestrictionCategoriesDto>()
                        .setPayload(payload)
                        .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
