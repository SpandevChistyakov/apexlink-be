package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.FullTicketDataForUser;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.dto.ticket.UserTicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.TicketMessageService;
import com.spandev.dating.service.iface.UserTicketService;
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
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final UserTicketService ticketService;

    private final TicketMessageService messageService;

    @PostMapping
    @RequireAppUser
    @Operation(description = "Получить список тикетов по категории все/открытые/закрытые")
    public ResponseEntity<ServerResponse<List<UserTicketDto>>> getTicketList(
            @RequestBody UserTicketDto ticketDto, @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<UserTicketDto>> res = ticketService.fetchTickets(currentUser, ticketDto);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }


    @RequireAppUser
    @GetMapping("/messages/{ticketUuidId}")
    @Operation(description = "Получить переписку по тикету")
    public ResponseEntity<ServerResponse<FullTicketDataForUser>> getTicketMessages(
            @PathVariable UUID ticketUuidId, @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<FullTicketDataForUser> res = ticketService.fetchTicketMessages(currentUser, ticketUuidId);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }


    @RequireAppUser
    @PostMapping("/messages")
    @Operation(description = "Отправить сообщение")
    public ResponseEntity<ServerResponse<List<TicketMessageDto>>> submitTicketMessages(
            @RequestBody @Valid TicketMessageDto msgDto,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<TicketMessageDto>> res = messageService.registerMessage(msgDto, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
