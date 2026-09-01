package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.annotation.RequireVerifiedActiveAppUser;
import com.spandev.dating.annotation.RequireVerifiedAppUser;
import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.BlackListService;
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
@RequestMapping("/api/blackList")
@RequiredArgsConstructor
public class BlackListController {

    private final BlackListService blackListService;

    @PostMapping("/add/{punished}")
    @RequireVerifiedActiveAppUser
    @Operation(summary = "Добавить в ЧС", description = "Добавить в ЧС")
    public ResponseEntity<ServerResponse<Void>> addToBlackList(
            @PathVariable UUID punished,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.SUCCESS);
        blackListService.addToBlackList(currentUser, punished);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/remove/{forgiven}")
    @RequireVerifiedActiveAppUser
    @Operation(summary = "Удалить из ЧС", description = "Удалить из ЧС")
    public ResponseEntity<Boolean> removeFromBlackList(
            @PathVariable UUID forgiven,
            @AuthenticationPrincipal User currentUser) {

        // userBlocked - был ли пользователь заблокирован администрацией или удалился
        boolean userBlocked = blackListService.removeFromBlackList(currentUser, forgiven);
        return new ResponseEntity<>(userBlocked, HttpStatus.OK);
    }

    @GetMapping("/{userUuid}")
    @RequireAppUser
    @Operation(summary = "Есть ли пользователь в ЧС", description = "Есть ли пользователь в ЧС")
    public ResponseEntity<ServerResponse<BlackLIstDto>> isInBlackList(
            @PathVariable UUID userUuid,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<BlackLIstDto> response = new ServerResponse<BlackLIstDto>().setStatus(Status.SUCCESS);
        BlackLIstDto blackList = blackListService.isInBlackList(currentUser, userUuid);
        response.setPayload(blackList);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}