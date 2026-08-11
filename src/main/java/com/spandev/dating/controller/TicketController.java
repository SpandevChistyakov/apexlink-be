package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.DataContainer;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.notifications.StaffMessagesDto;
import com.spandev.dating.dto.ticket.CloseTicketDataDto;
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
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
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
    public ResponseEntity<DataContainer<UserTicketDto>> getTicketList(
            @ParameterObject Pageable pageable,
            @RequestBody UserTicketDto ticketDto,
            @AuthenticationPrincipal User currentUser
    ) {

        DataContainer<UserTicketDto> res = ticketService.fetchTickets(currentUser, ticketDto, pageable);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }


    @RequireAppUser
    @GetMapping("/messages/{ticketUuidId}")
    @Operation(description = "Получить переписку по тикету")
    public ResponseEntity<ServerResponse<FullTicketDataForUser>> getTicketMessages(
            @PathVariable UUID ticketUuidId,
            @AuthenticationPrincipal User currentUser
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

    @RequireAppUser
    @GetMapping("/notificationsCnt")
    @Operation(description = "Получить количество новых уведомлений и сообщений по жалобам / обращениям в поддержку")
    public ResponseEntity<ServerResponse<StaffMessagesDto>> getNotificationsCnt(
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<StaffMessagesDto> res = messageService.getStaffMessagesDto(currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireAppUser
    @PostMapping("/resetTicketMessagesCnt/{ticketUuid}")
    @Operation(description = "Отметить все сообщения тикета как прочитанные")
    public ResponseEntity<ServerResponse<Void>> resetTicketMessagesCnt(
            @PathVariable UUID ticketUuid,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<Void> res = messageService.resetTicketMessagesCnt(ticketUuid, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/{ticketUuid}")
    @Operation(description = "Аннулировать назначение тикета")
    public ResponseEntity<ServerResponse<Void>> resetTicketAssignment(
            @PathVariable UUID ticketUuid,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<Void> res = ticketService.resetTicketAssignment(ticketUuid, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/close")
    @Operation(description = "Закрыть тикет")
    public ResponseEntity<ServerResponse<List<TicketMessageDto>>> closeTicket(
            @RequestBody CloseTicketDataDto closeTicketDataDto,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<TicketMessageDto>> res = ticketService.closeTicket(closeTicketDataDto, currentUser);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
