package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.ticket.MessageComplaintType;
import com.spandev.dating.enums.ticket.PhotoComplaintType;
import com.spandev.dating.enums.ticket.ProfileComplaintType;
import com.spandev.dating.service.iface.ComplaintService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @RequireAppUser
    @GetMapping("/profileComplaintCategories/{userUuid}")
    @Operation(description = "Получить список категорий жалоб по профилю")
    public ResponseEntity<ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>>> getProfileComplaintCategories(
            @PathVariable UUID userUuid,
            @AuthenticationPrincipal User currentUser
    ) {

        boolean exists = complaintService.hasActiveProfileComplaint(userUuid);
        Status status = exists ? Status.COMPLAINT_EXISTS : Status.SUCCESS;

        List<ProfileComplaintType.ComplaintCategoryDto> payload = exists ? null : ProfileComplaintType.CATEGORIES;

        ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>> response =
                new ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>>()
                        .setStatus(status)
                        .setPayload(payload);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireAppUser
    @GetMapping("/photoComplaintCategories/{photoId}")
    @Operation(description = "Получить список категорий жалоб по фото")
    public ResponseEntity<ServerResponse<List<PhotoComplaintType.ComplaintCategoryDto>>> getPhotoComplaintCategories(
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser
    ) {

        boolean exists = complaintService.hasActivePhotoComplaint(photoId);
        Status status = exists ? Status.COMPLAINT_EXISTS : Status.SUCCESS;

        List<PhotoComplaintType.ComplaintCategoryDto> payload = exists ? null : PhotoComplaintType.CATEGORIES;

        ServerResponse<List<PhotoComplaintType.ComplaintCategoryDto>> response =
                new ServerResponse<List<PhotoComplaintType.ComplaintCategoryDto>>()
                        .setStatus(status)
                        .setPayload(payload);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireAppUser
    @GetMapping("/messageComplaintCategories/{clientMsgId}")
    @Operation(description = "Получить список категорий жалоб по сообщениям")
    public ResponseEntity<ServerResponse<List<MessageComplaintType.ComplaintCategoryDto>>> getMessageComplaintCategories(
            @PathVariable UUID clientMsgId,
            @AuthenticationPrincipal User currentUser
    ) {

        boolean exists = complaintService.hasActiveMessageComplaint(clientMsgId);
        Status status = exists ? Status.MSG_COMPLAINT_EXISTS : Status.SUCCESS;

        List<MessageComplaintType.ComplaintCategoryDto> payload = exists ? null : MessageComplaintType.CATEGORIES;

        ServerResponse<List<MessageComplaintType.ComplaintCategoryDto>> response =
                new ServerResponse<List<MessageComplaintType.ComplaintCategoryDto>>()
                        .setStatus(status)
                        .setPayload(payload);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping
    @Operation(description = "Регистрация жалобы")
    public ResponseEntity<Void> submitComplaint(
            @RequestBody TicketDto ticketDto,
            @AuthenticationPrincipal User currentUser
    ) {

        complaintService.registerComplaint(ticketDto, currentUser);
        return ResponseEntity.noContent().build();
    }
}
