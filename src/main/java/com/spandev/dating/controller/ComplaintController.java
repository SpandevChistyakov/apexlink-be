package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.entity.User;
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

@Slf4j
@RestController
@RequestMapping("/api/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @RequireAppUser
    @GetMapping("/profileComplaintCategories")
    @Operation(description = "Получить список категорий жалоб по профилю")
    public ResponseEntity<ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>>> getProfileComplaintCategories(
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>> response =
                new ServerResponse<List<ProfileComplaintType.ComplaintCategoryDto>>()
                        .setStatus(Status.SUCCESS)
                        .setPayload(ProfileComplaintType.CATEGORIES);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping
    @Operation(description = "Получение жалобы на профиль")
    public ResponseEntity<Void> submitComplaint(
            @RequestBody TicketDto ticketDto,
            @AuthenticationPrincipal User currentUser
    ) {

        complaintService.registerComplaint(ticketDto, currentUser);
        return ResponseEntity.noContent().build();
    }
}
