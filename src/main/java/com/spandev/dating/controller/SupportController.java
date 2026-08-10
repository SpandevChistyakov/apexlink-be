package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.annotation.RequireSupportStaff;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ProcessTicketDto;
import com.spandev.dating.dto.ticket.SupportTicketsCountDto;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.SupportService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {

    private final SupportService supportService;

    @RequireAppUser
    @PostMapping
    @Operation(description = "Регистрация обращения в поддержку")
    public ResponseEntity<Void> submitComplaint(
            @RequestBody TicketDto ticketDto,
            @AuthenticationPrincipal User currentUser
    ) {

        supportService.registerRequest(ticketDto, currentUser);
        return ResponseEntity.noContent().build();
    }

    @RequireSupportStaff
    @GetMapping
    @Operation(description = "Получить очередное обращение для работы")
    public ResponseEntity<ServerResponse<ProcessTicketDto>> getComplaintToModerate(
            @RequestParam boolean personalQueue,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<ProcessTicketDto> response = supportService.getTicketToProcess(currentUser, personalQueue);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireSupportStaff
    @GetMapping("/cnt")
    @Operation(description = "Получить количество обращений в поддержку из общей очереди, ожидающих реакции")
    public ResponseEntity<ServerResponse<SupportTicketsCountDto>> getCntComplaintsToModerate(
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<SupportTicketsCountDto> response = supportService.getSupportTicketsCnt(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
