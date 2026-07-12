package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.TicketMessageService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/staffChat")
@RequiredArgsConstructor
public class StaffChatController {

    private final TicketMessageService messageService;

    @RequireModerator
    @PostMapping
    @Operation(description = "Сообщение от сотрудника")
    public ResponseEntity<ServerResponse<List<TicketMessageDto>>> registerMessage(
            @RequestBody @Valid TicketMessageDto messageDto,
            @AuthenticationPrincipal User currentUser
    ) {

        ServerResponse<List<TicketMessageDto>> response = messageService.registerMessage(messageDto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
