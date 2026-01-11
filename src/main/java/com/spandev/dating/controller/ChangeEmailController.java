package com.spandev.dating.controller;

import com.spandev.dating.dto.ChangeEmailRequestDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ChangeEmailService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class ChangeEmailController {

    private final ChangeEmailService emailService;

    @PostMapping
    @Operation(description = "Запрос на изменение email")
    public ResponseEntity<ServerResponse<Void>> changeEmailRequest(
            @RequestBody ChangeEmailRequestDto requestDto,
            @AuthenticationPrincipal User currentUser,
            HttpServletRequest httpRequest) {

        ServerResponse<Void> response = emailService.processChangeEmailRequest(currentUser, requestDto, httpRequest);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/confirmationCode")
    @Operation(description = "Код подтверждения с новой почты после запроса на изменение email")
    public ResponseEntity<ServerResponse<Void>> changeEmailConfirmCode(
            @RequestBody ChangeEmailRequestDto requestDto,
            @AuthenticationPrincipal User currentUser,
            HttpServletRequest httpRequest) {

        ServerResponse<Void> response = emailService.handleEmailChangeConfirmationCode(currentUser, requestDto, httpRequest);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/completeChange")
    @Operation(description = "Финальный шаг. Изменение Email")
    public ResponseEntity<ServerResponse<Void>> completeChangeEmail(
            @RequestBody ChangeEmailRequestDto requestDto,
            HttpServletRequest httpRequest) {

        ServerResponse<Void> response = emailService.handleCompleteChangeEmail(requestDto, httpRequest);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/forceCompleteChange")
    @Operation(description = "Деактивация запроса на изменение почты после истечения времени на ввод кода подтверждения или после 3 неверных попыток ввода")
    public ResponseEntity<ServerResponse<Void>> forceCompleteChangeEmail(
            @AuthenticationPrincipal User currentUser,
            HttpServletRequest httpRequest) {

        ServerResponse<Void> response = emailService.handleForceCompleteChangeEmail(currentUser, httpRequest);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
